package ge.seu.media.user;

import static org.hamcrest.Matchers.contains;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ge.seu.media.auth.SignedIn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class RoleRequestTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	private User boss;

	@BeforeEach
	void saveBoss() {
		boss = save("boss@seu.edu.ge", RoleState.ACTIVE);
		boss.describe("მთავარი", "ადმინი", Role.ADMIN);
	}

	private User save(String email, RoleState state) {
		var created = new User(email, state);
		created.describe("ნინო", "ბერიძე", Role.EDITOR);
		return users.save(created);
	}

	private ResultActions decide(User target, String decision) throws Exception {
		return mvc.perform(post("/admin/role-requests/" + target.getId() + "/" + decision)
				.with(SignedIn.as(boss)).with(csrf()));
	}

	@Test
	void listShowsOnlyConfirmedRequests() throws Exception {
		save("waiting@seu.edu.ge", RoleState.REQUESTED);
		save("unconfirmed@seu.edu.ge", RoleState.UNCONFIRMED);
		save("active@seu.edu.ge", RoleState.ACTIVE);

		mvc.perform(get("/admin/role-requests").with(SignedIn.as(boss)))
				.andExpect(jsonPath("$.items[*].email", contains("waiting@seu.edu.ge")))
				.andExpect(jsonPath("$.items[0].passwordHash").doesNotExist());
	}

	@Test
	void requestIsDecidedOnlyOnce() throws Exception {
		var first = save("first@seu.edu.ge", RoleState.REQUESTED);
		var second = save("second@seu.edu.ge", RoleState.REQUESTED);
		var unconfirmed = save("third@seu.edu.ge", RoleState.UNCONFIRMED);

		decide(first, "approve").andExpect(status().isNoContent());
		decide(second, "reject").andExpect(status().isNoContent());
		decide(first, "reject").andExpect(status().isConflict());
		decide(second, "approve").andExpect(status().isConflict());
		decide(unconfirmed, "approve").andExpect(status().isConflict());
		mvc.perform(post("/admin/role-requests/999999999/approve").with(SignedIn.as(boss)).with(csrf()))
				.andExpect(status().isNotFound());

		assertEquals(RoleState.ACTIVE, first.getRoleState());
		assertEquals(RoleState.REJECTED, second.getRoleState());
	}

	@Test
	void onlyAdminCanSeeAndDecide() throws Exception {
		var waiting = save("waiting@seu.edu.ge", RoleState.REQUESTED);

		for (var role : new String[] { "EDITOR", "UPLOADER" }) {
			mvc.perform(get("/admin/role-requests").with(user("someone").roles(role)))
					.andExpect(status().isForbidden());
			mvc.perform(post("/admin/role-requests/" + waiting.getId() + "/approve")
					.with(user("someone").roles(role)).with(csrf()))
					.andExpect(status().isForbidden());
		}
		mvc.perform(get("/admin/role-requests")).andExpect(status().isUnauthorized());
		assertEquals(RoleState.REQUESTED, waiting.getRoleState());
	}
}
