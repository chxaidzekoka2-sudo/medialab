package ge.seu.media.user;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ge.seu.media.auth.LinkSender;
import ge.seu.media.auth.SignedIn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class AdminUserTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	@MockitoBean
	LinkSender links;

	private User boss;

	@BeforeEach
	void saveBoss() {
		boss = save("boss@seu.edu.ge", Role.ADMIN, RoleState.ACTIVE);
	}

	private User save(String email, Role role, RoleState state) {
		var created = new User(email, state);
		created.describe("ნინო", "ბერიძე", role);
		created.changePassword("old-hash");
		return users.save(created);
	}

	private ResultActions act(User target, String action) throws Exception {
		return mvc.perform(post("/admin/users/" + target.getId() + "/" + action)
				.with(SignedIn.as(boss)).with(csrf()));
	}

	private ResultActions add(String email, RequestPostProcessor as) throws Exception {
		return mvc.perform(post("/admin/users").with(as).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content("""
						{"firstName":"გიო","lastName":"კაპანაძე","email":"%s","role":"EDITOR"}
						""".formatted(email)));
	}

	@Test
	void addedUserIsActiveAndSetsPasswordByLink() throws Exception {
		add("New@seu.edu.ge", SignedIn.as(boss)).andExpect(status().isCreated());

		var added = users.findByEmail("new@seu.edu.ge").orElseThrow();
		assertEquals(RoleState.ACTIVE, added.getRoleState());
		assertEquals(Role.EDITOR, added.getRole());
		var token = ArgumentCaptor.forClass(String.class);
		verify(links).sendInvitation(any(), token.capture());
		mvc.perform(post("/auth/reset").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"token\":\"%s\",\"password\":\"my-password\"}".formatted(token.getValue())))
				.andExpect(status().isNoContent());
		mvc.perform(post("/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"new@seu.edu.ge\",\"password\":\"my-password\"}"))
				.andExpect(status().isOk());
	}

	@Test
	void wrongDomainAndExistingAccountAreRefused() throws Exception {
		var rejected = save("rejected@seu.edu.ge", Role.UPLOADER, RoleState.REJECTED);

		add("a@gmail.com", SignedIn.as(boss)).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("EMAIL_DOMAIN"));
		add("rejected@seu.edu.ge", SignedIn.as(boss)).andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("EMAIL_TAKEN"));

		assertEquals(Role.UPLOADER, rejected.getRole());
		verify(links, never()).sendInvitation(any(), any());
	}

	@Test
	void addingUnconfirmedAccountDropsItsPassword() throws Exception {
		var unconfirmed = save("early@seu.edu.ge", Role.ADMIN, RoleState.UNCONFIRMED);

		add("early@seu.edu.ge", SignedIn.as(boss)).andExpect(status().isCreated());

		assertNull(unconfirmed.getPasswordHash());
		assertEquals(Role.EDITOR, unconfirmed.getRole());
	}

	@Test
	void revokeAndRestore() throws Exception {
		var active = save("active@seu.edu.ge", Role.UPLOADER, RoleState.ACTIVE);
		var rejected = save("rejected@seu.edu.ge", Role.UPLOADER, RoleState.REJECTED);
		var waiting = save("waiting@seu.edu.ge", Role.UPLOADER, RoleState.REQUESTED);

		mvc.perform(get("/admin/users").with(SignedIn.as(boss)))
				.andExpect(jsonPath("$.items[*].email", containsInAnyOrder("boss@seu.edu.ge", "active@seu.edu.ge", "rejected@seu.edu.ge")));

		act(active, "restore").andExpect(status().isConflict());
		act(active, "revoke").andExpect(status().isNoContent());
		assertEquals(RoleState.REVOKED, active.getRoleState());
		act(active, "revoke").andExpect(status().isConflict());
		act(active, "restore").andExpect(status().isNoContent());
		assertEquals(RoleState.ACTIVE, active.getRoleState());

		act(rejected, "restore").andExpect(status().isNoContent());
		assertEquals(RoleState.ACTIVE, rejected.getRoleState());
		act(waiting, "restore").andExpect(status().isConflict());
		act(waiting, "revoke").andExpect(status().isConflict());
	}

	@Test
	void lastAdminCannotBeRevoked() throws Exception {
		var second = save("second@seu.edu.ge", Role.ADMIN, RoleState.ACTIVE);

		act(second, "revoke").andExpect(status().isNoContent());
		act(boss, "revoke").andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("LAST_ADMIN"));
		assertEquals(RoleState.ACTIVE, boss.getRoleState());
	}

	@Test
	void onlyAdminManagesUsers() throws Exception {
		var active = save("active@seu.edu.ge", Role.UPLOADER, RoleState.ACTIVE);

		for (var role : new String[] { "EDITOR", "UPLOADER" }) {
			mvc.perform(get("/admin/users").with(user("someone").roles(role))).andExpect(status().isForbidden());
			add("new@seu.edu.ge", user("someone").roles(role)).andExpect(status().isForbidden());
			mvc.perform(post("/admin/users/" + active.getId() + "/revoke").with(user("someone").roles(role)).with(csrf()))
					.andExpect(status().isForbidden());
		}
		assertEquals(RoleState.ACTIVE, active.getRoleState());
	}
}
