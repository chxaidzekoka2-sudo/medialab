package ge.seu.media.material;

import static org.hamcrest.Matchers.contains;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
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
import org.junit.jupiter.api.BeforeEach;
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
class AdminMaterialTests {

	@Autowired
	MockMvc mvc;

	private static final String AUTHOR = "[{\"firstName\":\"ნინო\",\"lastName\":\"ბერიძე\",\"role\":\"ფოტოგრაფი\"}]";

	@Autowired
	UserRepository users;

	private User boss;

	@BeforeEach
	void saveBoss() {
		boss = new User("boss@seu.edu.ge", RoleState.ACTIVE);
		boss.describe("მთავარი", "ადმინი", Role.ADMIN);
		users.save(boss);
	}

	private MockHttpServletRequestBuilder asAdmin(MockHttpServletRequestBuilder request) {
		return request.with(SignedIn.as(boss)).with(csrf()).contentType(MediaType.APPLICATION_JSON);
	}

	private static String body(String section, String cover, String authors, String video, String photos) {
		return """
				{"section":"%s","title":"სათაური","description":"აღწერა","academicYear":2026,"semester":"FALL",
				"coverUrl":"%s","authors":%s,"pdfUrl":"","audioUrl":"","transcript":"","body":"","videoUrl":"%s",
				"durationSeconds":null,"photos":%s}
				""".formatted(section, cover, authors, video, photos);
	}

	private String create(String body) throws Exception {
		var json = mvc.perform(asAdmin(post("/admin/materials")).content(body))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(json, "$.publicId");
	}

	@Test
	void incompleteDraftCannotBePublished() throws Exception {
		var id = create(body("FRAME", "", "[]", "", "[]"));

		mvc.perform(asAdmin(post("/admin/materials/" + id + "/publish"))).andExpect(status().is(422));
		mvc.perform(get("/materials/" + id)).andExpect(status().isNotFound());
	}

	@Test
	void publishesKeepsPhotoCountAndDeactivates() throws Exception {
		var id = create(body("FRAME", "/c.jpg", AUTHOR, "", "[\"/a.jpg\",\"/b.jpg\",\"/c.jpg\"]"));
		mvc.perform(asAdmin(post("/admin/materials/" + id + "/publish"))).andExpect(status().isNoContent());

		mvc.perform(asAdmin(put("/admin/materials/" + id))
				.content(body("FRAME", "/c.jpg", AUTHOR, "", "[\"/b.jpg\",\"/a.jpg\"]")))
				.andExpect(status().isOk());
		mvc.perform(get("/materials/" + id))
				.andExpect(jsonPath("$.material.photoCount").value(2))
				.andExpect(jsonPath("$.photos").value(contains("/b.jpg", "/a.jpg")));

		mvc.perform(asAdmin(post("/admin/materials/" + id + "/deactivate"))).andExpect(status().isNoContent());
		mvc.perform(get("/materials/" + id)).andExpect(status().isNotFound());
	}

	@Test
	void remembersWhoIsSupervisor() throws Exception {
		var authors = "[{\"firstName\":\"ნინო\",\"lastName\":\"ბერიძე\",\"role\":\"ფოტოგრაფი\"},"
				+ "{\"firstName\":\"ქეთევან\",\"lastName\":\"სულაბერიძე\",\"role\":\"ლექტორი\",\"supervisor\":true}]";
		var id = create(body("FRAME", "/c.jpg", authors, "", "[\"/a.jpg\"]"));
		mvc.perform(asAdmin(post("/admin/materials/" + id + "/publish"))).andExpect(status().isNoContent());

		mvc.perform(get("/materials/" + id))
				.andExpect(jsonPath("$.material.authors[*].supervisor").value(contains(false, true)));
		mvc.perform(asAdmin(get("/admin/materials/" + id)))
				.andExpect(jsonPath("$.authors[*].supervisor").value(contains(false, true)));
	}

	@Test
	void keepsOnlyTheWorkOfItsSectionAndSectionCannotChange() throws Exception {
		var id = create(body("TV", "/c.jpg", AUTHOR, "https://youtu.be/abcdefghijk", "[\"/a.jpg\"]"));

		mvc.perform(asAdmin(get("/admin/materials/" + id))).andExpect(jsonPath("$.photos").isEmpty());
		mvc.perform(asAdmin(put("/admin/materials/" + id)).content(body("FRAME", "", "[]", "", "[]")))
				.andExpect(status().isConflict());
	}

	@Test
	void audioLinkMustBeSoundCloudTrack() throws Exception {
		var body = body("ON_AIR", "", "[]", "", "[]");
		for (String link : new String[] { "https://soundcloud.com/seu-media/episode-1", "https://m.soundcloud.com/seu/ep_1?si=abc",
				"https://soundcloud.com/seu/closed/s-AbC123" }) {
			var id = create(body.replace("\"audioUrl\":\"\"", "\"audioUrl\":\"" + link + "\""));
			mvc.perform(asAdmin(get("/admin/materials/" + id))).andExpect(jsonPath("$.audioUrl").value(link));
		}
		for (String link : new String[] { "https://example.com/audio", "https://soundcloud.com.example.com/a/b",
				"https://example.com/https://soundcloud.com/a/b", "http://soundcloud.com/a/b", "https://soundcloud.com/seu",
				"https://soundcloud.com/seu/sets/all", "https://on.soundcloud.com/AbC12" }) {
			mvc.perform(asAdmin(post("/admin/materials")).content(body.replace("\"audioUrl\":\"\"", "\"audioUrl\":\"" + link + "\"")))
					.andExpect(status().isBadRequest());
		}
	}

	@Test
	void rejectsBadLinksAndOtherRoles() throws Exception {
		for (String content : new String[] { body("TV", "", "[]", "https://example.com/video", "[]"),
				body("TV", "javascript:alert(1)", "[]", "", "[]"), body("FRAME", "", "[]", "", "[\"//evil/a.jpg\"]") }) {
			mvc.perform(asAdmin(post("/admin/materials")).content(content)).andExpect(status().isBadRequest());
		}
		mvc.perform(get("/admin/materials")).andExpect(status().isUnauthorized());
		mvc.perform(get("/admin/materials").with(user("u").roles("UPLOADER"))).andExpect(status().isForbidden());
	}

	@Test
	void storyNeedsTextAndOtherSectionsDoNotKeepIt() throws Exception {
		var story = body("STORIES", "/c.jpg", AUTHOR, "", "[]");
		var id = create(story);
		mvc.perform(asAdmin(post("/admin/materials/" + id + "/publish"))).andExpect(status().is(422));

		mvc.perform(asAdmin(put("/admin/materials/" + id)).content(story.replace("\"body\":\"\"", "\"body\":\"ტექსტი\"")))
				.andExpect(status().isOk());
		mvc.perform(asAdmin(post("/admin/materials/" + id + "/publish"))).andExpect(status().isNoContent());
		mvc.perform(get("/materials/" + id)).andExpect(jsonPath("$.body").value("ტექსტი"))
				.andExpect(jsonPath("$.material.section.nameGe").value("წაიკითხე"));

		var video = create(body("TV", "/c.jpg", AUTHOR, "", "[]").replace("\"body\":\"\"", "\"body\":\"ტექსტი\""));
		mvc.perform(asAdmin(get("/admin/materials/" + video))).andExpect(jsonPath("$.body").isEmpty());
	}
}
