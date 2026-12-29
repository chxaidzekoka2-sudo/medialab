package ge.seu.media.news;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import ge.seu.media.auth.SignedIn;
import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class AdminNewsTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	private static MockHttpServletRequestBuilder asAdmin(MockHttpServletRequestBuilder request) {
		return request.with(user("boss").roles("ADMIN")).with(csrf());
	}

	private static String body(String title, String imageUrl, String authors) {
		return """
				{"title":"%s","body":"ტექსტი","imageUrl":"%s","academicYear":2026,"semester":"FALL","authors":%s}
				""".formatted(title, imageUrl, authors);
	}

	private static final String AUTHOR = "[{\"firstName\":\"ნინო\",\"lastName\":\"ბერიძე\",\"role\":\"ჟურნალისტი\"}]";

	@Test
	void draftIsHiddenUntilPublishedAndHiddenAgainAfterDeactivation() throws Exception {
		var created = mvc.perform(asAdmin(post("/admin/news")).contentType(MediaType.APPLICATION_JSON)
				.content(body("პირველი", "", AUTHOR)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("DRAFT"))
				.andReturn().getResponse().getContentAsString();
		String id = JsonPath.read(created, "$.publicId");

		mvc.perform(get("/news/" + id)).andExpect(status().isNotFound());
		mvc.perform(asAdmin(put("/admin/news/" + id)).contentType(MediaType.APPLICATION_JSON)
				.content(body("შეცვლილი", "/demo/photo-1.jpg", AUTHOR)))
				.andExpect(jsonPath("$.title").value("შეცვლილი"));
		mvc.perform(asAdmin(post("/admin/news/" + id + "/publish"))).andExpect(status().isNoContent());
		mvc.perform(get("/news/" + id)).andExpect(jsonPath("$.news.title").value("შეცვლილი"));
		mvc.perform(asAdmin(post("/admin/news/" + id + "/publish"))).andExpect(status().isConflict());
		mvc.perform(asAdmin(post("/admin/news/" + id + "/deactivate"))).andExpect(status().isNoContent());
		mvc.perform(get("/news/" + id)).andExpect(status().isNotFound());
		mvc.perform(asAdmin(get("/admin/news"))).andExpect(jsonPath("$.items[0].status").value("DEACTIVATED"));
	}

	@Test
	void onlyAdministratorDeletesAndHistoryKeepsTitle() throws Exception {
		var boss = new User("boss@seu.edu.ge", RoleState.ACTIVE);
		boss.describe("მთავარი", "ადმინი", Role.ADMIN);
		users.save(boss);
		var created = mvc.perform(asAdmin(post("/admin/news")).contentType(MediaType.APPLICATION_JSON)
				.content(body("წასაშლელი", "", AUTHOR))).andReturn().getResponse().getContentAsString();
		String path = "/admin/news/" + JsonPath.read(created, "$.publicId");
		mvc.perform(asAdmin(post(path + "/publish"))).andExpect(status().isNoContent());

		mvc.perform(delete(path).param("confirm", "true").with(csrf())).andExpect(status().isUnauthorized());
		mvc.perform(delete(path).param("confirm", "true").with(user("u").roles("EDITOR")).with(csrf()))
				.andExpect(status().isForbidden());
		mvc.perform(delete(path).with(SignedIn.as(boss)).with(csrf())).andExpect(status().is(422));
		mvc.perform(asAdmin(get(path))).andExpect(status().isOk());

		mvc.perform(delete(path).param("confirm", "true").with(SignedIn.as(boss)).with(csrf()))
				.andExpect(status().isNoContent());
		mvc.perform(asAdmin(get(path))).andExpect(status().isNotFound());
		mvc.perform(get(path.replace("/admin", ""))).andExpect(status().isNotFound());
		mvc.perform(asAdmin(get("/admin/audit"))).andExpect(jsonPath("$.items[0].action").value("NEWS_DELETED"))
				.andExpect(jsonPath("$.items[0].materialTitle").value("წასაშლელი"));
	}

	@Test
	void rejectsInvalidInput() throws Exception {
		for (String content : new String[] { body(" ", "", AUTHOR), body("ა", "", "[]"),
				body("ა", "javascript:alert(1)", AUTHOR), body("ა", "//evil.example/x.jpg", AUTHOR) }) {
			mvc.perform(asAdmin(post("/admin/news")).contentType(MediaType.APPLICATION_JSON).content(content))
					.andExpect(status().isBadRequest());
		}
	}

	@Test
	void onlyAdministratorMayManageNews() throws Exception {
		mvc.perform(get("/admin/news")).andExpect(status().isUnauthorized());
		mvc.perform(get("/admin/news").with(user("u").roles("UPLOADER"))).andExpect(status().isForbidden());
		mvc.perform(post("/admin/news").with(user("u").roles("UPLOADER")).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content(body("ა", "", AUTHOR)))
				.andExpect(status().isForbidden());
	}
}
