package ge.seu.media.analytics;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class AnalyticsTests {

	private static final String BODY = """
			{"section":"TV","title":"სათაური","description":"აღწერა","academicYear":2026,"semester":"FALL","coverUrl":"/c.jpg",
			"authors":[{"firstName":"გიო","lastName":"ბერიძე","role":"ოპერატორი"}],"pdfUrl":"","audioUrl":"",
			"transcript":"","body":"","videoUrl":"https://youtu.be/abcdefghijk","durationSeconds":null,"photos":[]}
			""";
	private static final String COMMENT = "{\"comment\":\"მიზეზი\"}";

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	private User nino;
	private User gio;
	private User editor;
	private User boss;

	@BeforeEach
	void saveUsers() {
		nino = save("nino@seu.edu.ge", "აბაშიძე", Role.UPLOADER, RoleState.ACTIVE);
		gio = save("gio@seu.edu.ge", "ბერიძე", Role.UPLOADER, RoleState.ACTIVE);
		editor = save("editor@seu.edu.ge", "გელაშვილი", Role.EDITOR, RoleState.ACTIVE);
		boss = save("boss@seu.edu.ge", "დვალი", Role.ADMIN, RoleState.ACTIVE);
	}

	private User save(String email, String lastName, Role role, RoleState state) {
		var created = new User(email, state);
		created.describe("სახელი", lastName, role);
		return users.save(created);
	}

	private ResultActions send(User as, MockHttpServletRequestBuilder request) throws Exception {
		return mvc.perform(request.with(SignedIn.as(as)).with(csrf()).contentType(MediaType.APPLICATION_JSON));
	}

	private void done(User as, String path, String body) throws Exception {
		send(as, post(path).content(body)).andExpect(status().isNoContent());
	}

	private String draft(User as) throws Exception {
		var json = send(as, post("/my/materials").content(BODY)).andExpect(status().isCreated()).andReturn()
				.getResponse().getContentAsString();
		return JsonPath.read(json, "$.publicId");
	}

	private String submitted(User as) throws Exception {
		var id = draft(as);
		done(as, "/my/materials/" + id + "/submit", "");
		return id;
	}

	private String approved(User as) throws Exception {
		var id = submitted(as);
		done(boss, "/review/materials/" + id + "/approve", "");
		return id;
	}

	private void expectCounts(User of, int approved, int rejected) throws Exception {
		var row = "$.items[?(@.email == '" + of.getEmail() + "')]";
		send(boss, get("/admin/analytics").param("size", "100")).andExpect(status().isOk())
				.andExpect(jsonPath(row + ".approved", contains(approved)))
				.andExpect(jsonPath(row + ".rejected", contains(rejected)));
	}

	@Test
	void countsMatchDecisionsPerUploader() throws Exception {
		approved(nino);
		approved(nino);
		done(editor, "/review/materials/" + submitted(nino) + "/reject", COMMENT);
		// ამათ საბოლოო გადაწყვეტილება არ აქვს.
		done(editor, "/review/materials/" + submitted(nino) + "/return", COMMENT);
		submitted(nino);
		draft(nino);

		expectCounts(nino, 2, 1);
		expectCounts(gio, 0, 0);
	}

	@Test
	void repeatedPublishingCountsOnceAndDirectPublishingCounts() throws Exception {
		var id = approved(nino);
		done(boss, "/admin/materials/" + id + "/deactivate", "");
		done(boss, "/admin/materials/" + id + "/publish", "");
		expectCounts(nino, 1, 0);

		done(boss, "/admin/materials/" + submitted(nino) + "/publish", "");
		expectCounts(nino, 2, 0);
	}

	@Test
	void rejectedEditIsNotRejectedMaterial() throws Exception {
		var id = approved(nino);
		send(nino, put("/my/materials/" + id).content(BODY.replace("სათაური", "ახალი"))).andExpect(status().isOk());
		done(nino, "/my/materials/" + id + "/submit", "");
		send(boss, post("/review/materials/" + id + "/reject").param("kind", "EDIT").content(COMMENT))
				.andExpect(status().isNoContent());
		expectCounts(nino, 1, 0);
	}

	@Test
	void deletedMaterialAndRevokedUploaderStillCount() throws Exception {
		var id = approved(nino);
		done(nino, "/my/materials/" + id + "/removal", "{\"kind\":\"DELETE\"}");
		send(boss, post("/review/materials/" + id + "/approve").param("kind", "DELETE")).andExpect(status().isNoContent());
		nino.changeState(RoleState.REVOKED);
		gio.changeState(RoleState.REVOKED);

		expectCounts(nino, 1, 0);
		send(boss, get("/admin/analytics").param("size", "100"))
				.andExpect(jsonPath("$.items[*].email", not(hasItem(gio.getEmail()))));
	}

	@Test
	void listsOnlyUploadersByPages() throws Exception {
		send(boss, get("/admin/analytics").param("size", "100"))
				.andExpect(jsonPath("$.items[*].email", contains(nino.getEmail(), gio.getEmail())));
		send(boss, get("/admin/analytics").param("size", "1").param("page", "1"))
				.andExpect(jsonPath("$.items[*].email", contains(gio.getEmail()))).andExpect(jsonPath("$.totalPages").value(2));
	}

	@Test
	void onlyAdminSeesAnalytics() throws Exception {
		send(nino, get("/admin/analytics")).andExpect(status().isForbidden());
		send(editor, get("/admin/analytics")).andExpect(status().isForbidden());
		mvc.perform(get("/admin/analytics")).andExpect(status().isUnauthorized());
	}
}
