package ge.seu.media.profile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import ge.seu.media.auth.AccountPrincipal;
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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

// TD-14.27: პროფილში მხოლოდ გამოქვეყნებული მასალები ჩანს (ატვირთული ან ავტორის მეილით), ელფოსტა არ ბრუნდება.
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class ProfileTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	User student;
	User editor;
	User admin;

	@BeforeEach
	void people() {
		student = person("student@seu.edu.ge", Role.UPLOADER);
		editor = person("editor@seu.edu.ge", Role.EDITOR);
		admin = person("admin@seu.edu.ge", Role.ADMIN);
	}

	private User person(String email, Role role) {
		var user = new User(email, RoleState.ACTIVE);
		user.describe("ნინო", email.substring(0, email.indexOf('@')), role);
		return users.save(user);
	}

	private ResultActions as(User user, MockHttpServletRequestBuilder request) throws Exception {
		return mvc.perform(request.with(authentication(AccountPrincipal.authentication(user))).with(csrf())
				.contentType(MediaType.APPLICATION_JSON));
	}

	private static String frame(String title, String email) {
		return """
				{"section":"FRAME","title":"%s","description":"აღწერა","academicYear":2026,"semester":"FALL",
				"coverUrl":"/c.jpg","authors":[{"firstName":"ნინო","lastName":"student","role":"ფოტოგრაფი","email":%s}],
				"pdfUrl":"","audioUrl":"","transcript":"","videoUrl":"","durationSeconds":null,"photos":["/a.jpg"]}
				""".formatted(title, email);
	}

	private String create(User user, String path, String body) throws Exception {
		var json = as(user, post(path).content(body)).andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(json, "$.publicId");
	}

	@Test
	void profileShowsOnlyPublishedWorkAndNoEmail() throws Exception {
		var uploaded = create(student, "/panel/materials", frame("ატვირთული", "null"));
		as(student, post("/panel/materials/" + uploaded + "/submit")).andExpect(status().isNoContent());
		as(editor, post("/panel/review/" + uploaded + "/approve")).andExpect(status().isNoContent());

		var pending = create(student, "/panel/materials", frame("გაგზავნილი", "null"));
		as(student, post("/panel/materials/" + pending + "/submit")).andExpect(status().isNoContent());
		create(student, "/panel/materials", frame("მონახაზი", "null"));

		var credited = create(admin, "/admin/materials", frame("ავტორად", "\" Student@SEU.edu.ge \""));
		as(admin, post("/admin/materials/" + credited + "/publish")).andExpect(status().isNoContent());
		var namesake = create(admin, "/admin/materials", frame("სეხნია", "null"));
		as(admin, post("/admin/materials/" + namesake + "/publish")).andExpect(status().isNoContent());

		var code = student.getProfileCode();
		var profile = mvc.perform(get("/profiles/" + code)).andExpect(status().isOk())
				.andExpect(jsonPath("$.firstName").value("ნინო"))
				.andReturn().getResponse().getContentAsString();
		var works = mvc.perform(get("/materials").param("profile", code))
				.andExpect(jsonPath("$.items[*].publicId", containsInAnyOrder(uploaded, credited)))
				.andReturn().getResponse().getContentAsString();
		var detail = mvc.perform(get("/materials/" + credited)).andReturn().getResponse().getContentAsString();
		for (var body : new String[] { profile, works, detail }) {
			assertThat(body.toLowerCase()).doesNotContain("student@seu.edu.ge").doesNotContain("\"email\"");
		}

		as(admin, get("/admin/materials/" + credited)).andExpect(jsonPath("$.authors[0].email").value("student@seu.edu.ge"));
		mvc.perform(get("/profiles/nosuchcode00")).andExpect(status().isNotFound());
	}

	@Test
	void authorEmailMustBeSeu() throws Exception {
		as(admin, post("/admin/materials").content(frame("გარე", "\"nino@gmail.com\""))).andExpect(status().isBadRequest());
		create(admin, "/admin/materials", frame("ცარიელი", "\"\""));
	}
}
