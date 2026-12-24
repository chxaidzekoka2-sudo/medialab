package ge.seu.media.material;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

// BRD 5, 7, 8, 13 (სცენარები 1, 6, 9); TD-14.25, TD-14.26.
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class PanelWorkflowTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	User uploader;
	User other;
	User editor;
	User admin;

	@BeforeEach
	void people() {
		uploader = person("uploader@seu.edu.ge", Role.UPLOADER, RoleState.ACTIVE);
		other = person("other@seu.edu.ge", Role.UPLOADER, RoleState.ACTIVE);
		editor = person("editor@seu.edu.ge", Role.EDITOR, RoleState.ACTIVE);
		admin = person("admin@seu.edu.ge", Role.ADMIN, RoleState.ACTIVE);
	}

	private User person(String email, Role role, RoleState state) {
		var user = new User(email, state);
		user.describe("სახელი", email.substring(0, email.indexOf('@')), role);
		return users.save(user);
	}

	private ResultActions as(User user, MockHttpServletRequestBuilder request) throws Exception {
		return mvc.perform(request.with(authentication(AccountPrincipal.authentication(user))).with(csrf())
				.contentType(MediaType.APPLICATION_JSON));
	}

	private static String frame(String title) {
		return """
				{"section":"FRAME","title":"%s","description":"აღწერა","academicYear":2026,"semester":"FALL",
				"coverUrl":"/c.jpg","authors":[{"firstName":"ნინო","lastName":"ბერიძე","role":"ფოტოგრაფი"}],
				"pdfUrl":"","audioUrl":"","transcript":"","videoUrl":"","durationSeconds":null,"photos":["/a.jpg"]}
				""".formatted(title);
	}

	private String draft(User owner, String title) throws Exception {
		var json = as(owner, post("/panel/materials").content(frame(title)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(json, "$.publicId");
	}

	private String published(User owner, String title) throws Exception {
		var id = draft(owner, title);
		as(owner, post("/panel/materials/" + id + "/submit")).andExpect(status().isNoContent());
		as(editor, post("/panel/review/" + id + "/approve")).andExpect(status().isNoContent());
		return id;
	}

	@Test
	void submittedMaterialAppearsOnlyAfterEditorApproves() throws Exception {
		var id = draft(uploader, "ფოტორეპორტაჟი");
		as(uploader, post("/panel/materials/" + id + "/submit")).andExpect(status().isNoContent());
		mvc.perform(get("/materials/" + id)).andExpect(status().isNotFound());

		as(editor, get("/panel/inbox")).andExpect(jsonPath("$.review").value(1)).andExpect(jsonPath("$.unread").value(1));
		as(editor, get("/panel/review")).andExpect(jsonPath("$.items[*].publicId", contains(id)));
		as(editor, get("/panel/materials/" + id)).andExpect(jsonPath("$.ownerName").value("სახელი uploader"));
		as(editor, post("/panel/review/" + id + "/approve")).andExpect(status().isNoContent());

		mvc.perform(get("/materials/" + id)).andExpect(status().isOk());
		as(uploader, get("/panel/notifications")).andExpect(jsonPath("$.items[0].action").value("APPROVED"));
		as(admin, get("/admin/history")).andExpect(jsonPath("$.items[*].action", hasItem("SUBMITTED")))
				.andExpect(jsonPath("$.items[0].action").value("APPROVED"));
	}

	@Test
	void returnedMaterialIsFixedAndRejectedCannotComeBack() throws Exception {
		var id = draft(uploader, "პირველი");
		as(uploader, post("/panel/materials/" + id + "/submit"));
		as(editor, post("/panel/review/" + id + "/return").content("{\"comment\":\"\"}")).andExpect(status().isBadRequest());
		as(editor, post("/panel/review/" + id + "/return").content("{\"comment\":\"სათაურში შეცდომაა\"}"))
				.andExpect(status().isNoContent());
		as(uploader, get("/panel/materials/" + id)).andExpect(jsonPath("$.status").value("RETURNED"))
				.andExpect(jsonPath("$.decisionComment").value("სათაურში შეცდომაა"));

		as(uploader, put("/panel/materials/" + id).content(frame("გასწორებული"))).andExpect(status().isOk());
		as(uploader, post("/panel/materials/" + id + "/submit")).andExpect(status().isNoContent());
		as(editor, post("/panel/review/" + id + "/reject").content("{\"comment\":\"საიტისთვის არ გამოდგება\"}"))
				.andExpect(status().isNoContent());

		as(uploader, post("/panel/materials/" + id + "/submit")).andExpect(status().isConflict());
		as(uploader, put("/panel/materials/" + id).content(frame("კიდევ"))).andExpect(status().isConflict());
		as(admin, post("/admin/materials/" + id + "/publish")).andExpect(status().isConflict());
	}

	@Test
	void editorCannotApproveOwnWorkOrUseAdminPages() throws Exception {
		var own = draft(editor, "რედაქტორის");
		as(editor, post("/panel/materials/" + own + "/submit")).andExpect(status().isNoContent());

		as(editor, get("/panel/review")).andExpect(jsonPath("$.items[*].publicId", not(hasItem(own))));
		as(editor, post("/panel/review/" + own + "/approve")).andExpect(status().isForbidden());
		as(admin, post("/panel/review/" + own + "/approve")).andExpect(status().isNoContent());

		as(editor, get("/admin/materials")).andExpect(status().isForbidden());
		as(editor, delete("/admin/materials/" + own)).andExpect(status().isForbidden());
		as(uploader, get("/panel/review")).andExpect(status().isForbidden());
	}

	@Test
	void uploaderSeesAndChangesOnlyOwnMaterial() throws Exception {
		var theirs = draft(other, "სხვისი");

		as(uploader, get("/panel/materials/" + theirs)).andExpect(status().isNotFound());
		as(uploader, put("/panel/materials/" + theirs).content(frame("ჩემი"))).andExpect(status().isNotFound());
		as(uploader, post("/panel/materials/" + theirs + "/submit")).andExpect(status().isNotFound());
		as(uploader, get("/panel/materials")).andExpect(jsonPath("$.items[*].publicId", not(hasItem(theirs))));
		// რედაქტორი სხვის მონახაზს ვერ ხედავს: მხოლოდ გაგზავნილს.
		as(editor, get("/panel/materials/" + theirs)).andExpect(status().isNotFound());
	}

	@Test
	void unconfirmedRoleCannotUsePanel() throws Exception {
		var waiting = person("waiting@seu.edu.ge", Role.UPLOADER, RoleState.REQUESTED);
		as(waiting, post("/panel/materials").content(frame("ცდა"))).andExpect(status().isForbidden());
		mvc.perform(get("/panel/materials")).andExpect(status().isUnauthorized());
	}

	@Test
	void editOfPublishedMaterialShowsOnlyAfterApproval() throws Exception {
		var id = published(uploader, "ძველი");

		as(uploader, put("/panel/materials/" + id).content(frame("ახალი"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.requestKind").value("EDIT"));
		mvc.perform(get("/materials/" + id)).andExpect(jsonPath("$.material.title").value("ძველი"));
		as(editor, get("/panel/materials/" + id)).andExpect(jsonPath("$.title").value("ახალი"));

		as(editor, post("/panel/review/" + id + "/approve")).andExpect(status().isNoContent());
		mvc.perform(get("/materials/" + id)).andExpect(jsonPath("$.material.title").value("ახალი"));
	}

	@Test
	void incompleteEditOfPublishedMaterialIsRefused() throws Exception {
		var id = published(uploader, "სრული");
		as(uploader, put("/panel/materials/" + id).content(frame("სრული").replace("\"/c.jpg\"", "\"\"")))
				.andExpect(status().is(422));
	}

	@Test
	void deactivationAndDeletionWaitForAdmin() throws Exception {
		var id = published(uploader, "მასალა");

		as(uploader, post("/panel/materials/" + id + "/request-deactivation")).andExpect(status().isNoContent());
		as(uploader, post("/panel/materials/" + id + "/request-deletion")).andExpect(status().isConflict());
		mvc.perform(get("/materials/" + id)).andExpect(status().isOk());
		as(editor, post("/admin/material-requests/" + id + "/approve")).andExpect(status().isForbidden());
		as(admin, get("/panel/inbox")).andExpect(jsonPath("$.materialRequests").value(1));

		as(admin, post("/admin/material-requests/" + id + "/approve")).andExpect(status().isNoContent());
		mvc.perform(get("/materials/" + id)).andExpect(status().isNotFound());
		as(uploader, get("/panel/materials/" + id)).andExpect(jsonPath("$.status").value("DEACTIVATED"));

		as(uploader, post("/panel/materials/" + id + "/request-deletion")).andExpect(status().isNoContent());
		as(admin, post("/admin/material-requests/" + id + "/approve")).andExpect(status().isNoContent());
		as(uploader, get("/panel/materials/" + id)).andExpect(status().isNotFound());
		as(admin, get("/admin/history")).andExpect(jsonPath("$.items[0].action").value("DELETED"))
				.andExpect(jsonPath("$.items[0].materialTitle").value("მასალა"));
	}

	@Test
	void declinedRequestLeavesMaterialAsIs() throws Exception {
		var id = published(uploader, "რჩება");
		as(uploader, post("/panel/materials/" + id + "/request-deletion")).andExpect(status().isNoContent());
		as(admin, post("/admin/material-requests/" + id + "/decline").content("{\"comment\":\"ჯერ საჭიროა\"}"))
				.andExpect(status().isNoContent());

		mvc.perform(get("/materials/" + id)).andExpect(status().isOk());
		as(uploader, get("/panel/notifications")).andExpect(jsonPath("$.items[0].action").value("REQUEST_DECLINED"))
				.andExpect(jsonPath("$.items[0].comment").value("ჯერ საჭიროა"));
		as(uploader, post("/panel/notifications/read")).andExpect(status().isNoContent());
		as(uploader, get("/panel/inbox")).andExpect(jsonPath("$.unread").value(0));
	}

	@Test
	void adminPublishesOwnMaterialDirectlyAndDeletes() throws Exception {
		var id = draft(admin, "საერთო ნომერი");
		as(admin, post("/admin/materials/" + id + "/publish")).andExpect(status().isNoContent());
		mvc.perform(get("/materials/" + id)).andExpect(status().isOk());

		as(admin, delete("/admin/materials/" + id)).andExpect(status().isNoContent());
		mvc.perform(get("/materials/" + id)).andExpect(status().isNotFound());
		as(admin, get("/admin/materials/" + id)).andExpect(status().isNotFound());
	}
}
