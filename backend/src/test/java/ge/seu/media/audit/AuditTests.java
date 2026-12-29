package ge.seu.media.audit;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ge.seu.media.auth.LinkSender;
import ge.seu.media.auth.SignedIn;
import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class AuditTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	@Autowired
	AuditRepository entries;

	@MockitoBean
	LinkSender links;

	private User boss;

	@BeforeEach
	void saveBoss() {
		boss = save("boss@seu.edu.ge", "მთავარი", Role.ADMIN, RoleState.ACTIVE);
	}

	private User save(String email, String firstName, Role role, RoleState state) {
		var created = new User(email, state);
		created.describe(firstName, "ბერიძე", role);
		return users.save(created);
	}

	private ResultActions act(User as, String path) throws Exception {
		return mvc.perform(post(path).with(SignedIn.as(as)).with(csrf()));
	}

	private ResultActions requestAgain(User as, String role) throws Exception {
		return mvc.perform(post("/role-requests").with(SignedIn.as(as)).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content("{\"role\":" + role + "}"));
	}

	@Test
	void everyRoleChangeIsRecordedNewestFirst() throws Exception {
		var nino = save("nino@seu.edu.ge", "ნინო", Role.UPLOADER, RoleState.REQUESTED);
		var request = "/admin/role-requests/" + nino.getId();
		var account = "/admin/users/" + nino.getId();

		act(boss, request + "/reject").andExpect(status().isNoContent());
		act(boss, account + "/restore").andExpect(status().isNoContent());
		act(boss, account + "/revoke").andExpect(status().isNoContent());
		requestAgain(nino, "\"EDITOR\"").andExpect(status().isNoContent());
		act(boss, request + "/approve").andExpect(status().isNoContent());

		mvc.perform(get("/admin/audit").with(SignedIn.as(boss))).andExpect(status().isOk())
				.andExpect(jsonPath("$.items[*].action",
						contains("APPROVED", "REQUESTED", "REVOKED", "RESTORED", "REJECTED")))
				.andExpect(jsonPath("$.items[*].role",
						contains("EDITOR", "EDITOR", "UPLOADER", "UPLOADER", "UPLOADER")))
				.andExpect(jsonPath("$.items[*].userEmail", everyItem(is("nino@seu.edu.ge"))))
				.andExpect(jsonPath("$.items[0].actorName").value("მთავარი ბერიძე"))
				.andExpect(jsonPath("$.items[1].actorName").value("ნინო ბერიძე"));
	}

	@Test
	void addedUserIsRecordedAndRefusedActionIsNot() throws Exception {
		mvc.perform(post("/admin/users").with(SignedIn.as(boss)).with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"firstName\":\"გიო\",\"lastName\":\"კაპანაძე\",\"email\":\"gio@seu.edu.ge\",\"role\":\"EDITOR\"}"))
				.andExpect(status().isCreated());
		act(boss, "/admin/users/" + boss.getId() + "/revoke").andExpect(status().isConflict());

		mvc.perform(get("/admin/audit").with(SignedIn.as(boss)))
				.andExpect(jsonPath("$.items", hasSize(1)))
				.andExpect(jsonPath("$.items[0].action").value("ADDED"));
	}

	@Test
	void onlyRejectedOrRevokedCanRequestAgainAndGetNoRightsYet() throws Exception {
		var revoked = save("revoked@seu.edu.ge", "ნინო", Role.ADMIN, RoleState.REVOKED);
		var active = save("active@seu.edu.ge", "გიო", Role.UPLOADER, RoleState.ACTIVE);

		requestAgain(revoked, "null").andExpect(status().isBadRequest());
		requestAgain(revoked, "\"ADMIN\"").andExpect(status().isNoContent());
		requestAgain(revoked, "\"ADMIN\"").andExpect(status().isConflict());
		requestAgain(active, "\"ADMIN\"").andExpect(status().isConflict());

		assertEquals(RoleState.REQUESTED, revoked.getRoleState());
		assertEquals(Role.UPLOADER, active.getRole());
		assertEquals(1, entries.count());
		mvc.perform(get("/admin/users").with(SignedIn.as(revoked))).andExpect(status().isForbidden());
		mvc.perform(post("/role-requests").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"role\":\"ADMIN\"}")).andExpect(status().isUnauthorized());
	}

	@Test
	void onlyAdminSeesHistory() throws Exception {
		for (var role : new Role[] { Role.EDITOR, Role.UPLOADER }) {
			var other = save(role + "@seu.edu.ge", "ნინო", role, RoleState.ACTIVE);
			mvc.perform(get("/admin/audit").with(SignedIn.as(other))).andExpect(status().isForbidden());
		}
		mvc.perform(get("/admin/audit")).andExpect(status().isUnauthorized());
	}
}
