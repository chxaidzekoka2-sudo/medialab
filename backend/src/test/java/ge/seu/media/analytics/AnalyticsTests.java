package ge.seu.media.analytics;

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

// TD-14.28: ანალიტიკის რაოდენობები ემთხვევა დადასტურებებსა და უარყოფებს; გვერდს მხოლოდ ადმინი ხედავს.
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class AnalyticsTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	User student;
	User other;
	User editor;
	User admin;

	@BeforeEach
	void people() {
		student = person("student@seu.edu.ge", Role.UPLOADER);
		other = person("other@seu.edu.ge", Role.UPLOADER);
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

	private String submitted(User owner, String title) throws Exception {
		var id = create(owner, "/panel/materials", frame(title, "null"));
		as(owner, post("/panel/materials/" + id + "/submit")).andExpect(status().isNoContent());
		return id;
	}

	@Test
	void countsMatchDecisions() throws Exception {
		as(editor, post("/panel/review/" + submitted(student, "პირველი") + "/approve")).andExpect(status().isNoContent());
		var later = submitted(student, "მეორე");
		as(editor, post("/panel/review/" + later + "/approve")).andExpect(status().isNoContent());
		// დეაქტივირებული მაინც დადასტურებულად ითვლება: ერთხელ გამოქვეყნდა.
		as(admin, post("/admin/materials/" + later + "/deactivate")).andExpect(status().isNoContent());
		as(editor, post("/panel/review/" + submitted(student, "მესამე") + "/reject").content("{\"comment\":\"არ გამოდგება\"}"))
				.andExpect(status().isNoContent());
		create(student, "/panel/materials", frame("მონახაზი", "null"));
		submitted(other, "ელოდება");

		var row = "$.items[?(@.userId == %d)].%s";
		as(admin, get("/admin/analytics"))
				.andExpect(status().isOk())
				.andExpect(jsonPath(row.formatted(student.getId(), "approved")).value(2))
				.andExpect(jsonPath(row.formatted(student.getId(), "rejected")).value(1))
				.andExpect(jsonPath(row.formatted(student.getId(), "total")).value(4))
				.andExpect(jsonPath(row.formatted(other.getId(), "approved")).value(0))
				.andExpect(jsonPath(row.formatted(other.getId(), "total")).value(1));
	}

	@Test
	void onlyAdminSeesAnalytics() throws Exception {
		as(editor, get("/admin/analytics")).andExpect(status().isForbidden());
		as(student, get("/admin/analytics")).andExpect(status().isForbidden());
		mvc.perform(get("/admin/analytics")).andExpect(status().isUnauthorized());
	}
}
