package ge.seu.media.material;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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
import jakarta.persistence.EntityManager;
import java.nio.charset.StandardCharsets;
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
class MaterialChangeTests {

	private static final String COMMENT = "{\"comment\":\" გაასწორეთ სათაური \"}";

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	@Autowired
	EntityManager entities;

	private User uploader;
	private User editor;
	private User boss;

	@BeforeEach
	void saveUsers() {
		uploader = save("uploader@seu.edu.ge", "ნინო", Role.UPLOADER);
		editor = save("editor@seu.edu.ge", "გიო", Role.EDITOR);
		boss = save("boss@seu.edu.ge", "ანა", Role.ADMIN);
	}

	private User save(String email, String firstName, Role role) {
		var created = new User(email, RoleState.ACTIVE);
		created.describe(firstName, "ბერიძე", role);
		return users.save(created);
	}

	private ResultActions send(User as, MockHttpServletRequestBuilder request) throws Exception {
		return mvc.perform(request.with(SignedIn.as(as)).with(csrf()).contentType(MediaType.APPLICATION_JSON));
	}

	private static String body(String title, String cover) {
		return """
				{"section":"TV","title":"%s","description":"აღწერა","academicYear":2026,"semester":"FALL","coverUrl":"%s",
				"authors":[{"firstName":"ნინო","lastName":"ბერიძე","role":"ოპერატორი"}],"pdfUrl":"","audioUrl":"",
				"transcript":"","body":"","videoUrl":"https://youtu.be/abcdefghijk","durationSeconds":null,"photos":[]}
				""".formatted(title, cover);
	}

	private String create(User as, String cover) throws Exception {
		var json = send(as, post("/my/materials").content(body("სათაური", cover))).andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(json, "$.publicId");
	}

	private String submitted(User as) throws Exception {
		var id = create(as, "/c.jpg");
		send(as, post("/my/materials/" + id + "/submit")).andExpect(status().isNoContent());
		return id;
	}

	private ResultActions decide(User as, String id, String decision, String kind) throws Exception {
		return send(as, post("/review/materials/" + id + "/" + decision).param("kind", kind).content(COMMENT));
	}

	private String published(User as) throws Exception {
		var id = submitted(as);
		decide(boss, id, "approve", "MATERIAL").andExpect(status().isNoContent());
		return id;
	}

	private void edit(User as, String id, String title) throws Exception {
		send(as, put("/my/materials/" + id).content(body(title, "/new.jpg"))).andExpect(status().isOk());
	}

	private void submitEdit(String id, String title) throws Exception {
		edit(uploader, id, title);
		send(uploader, post("/my/materials/" + id + "/submit")).andExpect(status().isNoContent());
	}

	private ResultActions requestRemoval(User as, String id, String kind) throws Exception {
		return send(as, post("/my/materials/" + id + "/removal").content("{\"kind\":\"" + kind + "\"}"));
	}

	private void publicTitleIs(String id, String title) throws Exception {
		mvc.perform(get("/materials/" + id)).andExpect(status().isOk())
				.andExpect(jsonPath("$.material.title").value(title));
	}

	private void inReview(User as, String... kinds) throws Exception {
		var list = send(as, get("/review/materials")).andExpect(status().isOk())
				.andExpect(jsonPath("$.items.length()").value(kinds.length));
		for (int i = 0; i < kinds.length; i++) {
			list.andExpect(jsonPath("$.items[" + i + "].kind").value(kinds[i]));
		}
		send(as, get("/notifications/summary")).andExpect(jsonPath("$.reviews").value(kinds.length));
	}

	@Test
	void siteShowsOldVersionUntilEditIsApproved() throws Exception {
		var id = published(uploader);
		edit(uploader, id, "ახალი");
		publicTitleIs(id, "სათაური");
		inReview(editor);
		send(uploader, get("/my/materials/" + id)).andExpect(jsonPath("$.title").value("ახალი"))
				.andExpect(jsonPath("$.status").value("PUBLISHED")).andExpect(jsonPath("$.change.editStatus").value("DRAFT"));

		send(uploader, post("/my/materials/" + id + "/submit")).andExpect(status().isNoContent());
		publicTitleIs(id, "სათაური");
		inReview(editor, "EDIT");
		send(editor, get("/review/materials/" + id)).andExpect(jsonPath("$.detail.material.title").value("ახალი"))
				.andExpect(jsonPath("$.changed", contains("title", "coverUrl")));
		send(uploader, put("/my/materials/" + id).content(body("სხვა", "/c.jpg"))).andExpect(status().isConflict());
		send(boss, put("/admin/materials/" + id).content(body("სხვა", "/c.jpg"))).andExpect(status().isConflict());

		decide(editor, id, "approve", "EDIT").andExpect(status().isNoContent());
		publicTitleIs(id, "ახალი");
		inReview(editor);
		send(uploader, get("/my/materials")).andExpect(jsonPath("$.items[0].change.editStatus").value(nullValue()));
		send(uploader, get("/notifications")).andExpect(jsonPath("$.items[0].kind").value("EDIT_APPROVED"));
	}

	@Test
	void replacedVersionsAreKeptForAdminOnly() throws Exception {
		var id = published(uploader);
		var versions = "/admin/materials/" + id + "/versions";
		send(boss, get(versions)).andExpect(status().isOk()).andExpect(jsonPath("$.items").isEmpty());

		submitEdit(id, "მეორე");
		send(boss, get(versions)).andExpect(jsonPath("$.items").isEmpty());
		decide(editor, id, "approve", "EDIT").andExpect(status().isNoContent());
		// ადმინის პირდაპირი ცვლილებაც ვერსიაა, უცვლელი შენახვა კი არა.
		for (int i = 0; i < 2; i++) {
			send(boss, put("/admin/materials/" + id).content(body("მესამე", "/new.jpg"))).andExpect(status().isOk());
		}

		publicTitleIs(id, "მესამე");
		send(boss, get(versions)).andExpect(jsonPath("$.items[*].number", contains(2, 1)))
				.andExpect(jsonPath("$.items[*].title", contains("მეორე", "სათაური")))
				.andExpect(jsonPath("$.items[*].replacedByName", contains("ანა ბერიძე", "გიო ბერიძე")));
		// ჩანაწერები ბაზიდან თავიდან იკითხება, როგორც ნამდვილ მოთხოვნაზე.
		entities.flush();
		entities.clear();
		send(boss, get(versions + "/1")).andExpect(jsonPath("$.detail.material.title").value("სათაური"))
				.andExpect(jsonPath("$.detail.material.coverUrl").value("/c.jpg"))
				.andExpect(jsonPath("$.detail.material.authors[0].firstName").value("ნინო"))
				.andExpect(jsonPath("$.changed", contains("title", "coverUrl")));
		send(boss, get(versions + "/3")).andExpect(status().isNotFound());
		send(boss, get("/admin/materials/unknown/versions")).andExpect(status().isNotFound());

		for (var other : new User[] { uploader, editor }) {
			send(other, get(versions)).andExpect(status().isForbidden());
			send(other, get(versions + "/1")).andExpect(status().isForbidden());
		}
		mvc.perform(get(versions)).andExpect(status().isUnauthorized());

		requestRemoval(uploader, id, "DELETE").andExpect(status().isNoContent());
		decide(boss, id, "approve", "DELETE").andExpect(status().isNoContent());
		send(boss, get(versions)).andExpect(status().isNotFound());
	}

	@Test
	void unpublishedMaterialHasNoVersions() throws Exception {
		var id = create(uploader, "/c.jpg");
		edit(uploader, id, "ახალი");
		send(boss, put("/admin/materials/" + id).content(body("სხვა", "/c.jpg"))).andExpect(status().isOk());
		send(boss, get("/admin/materials/" + id + "/versions")).andExpect(jsonPath("$.items").isEmpty());
	}

	@Test
	void returnedOrRejectedEditLeavesMaterialPublished() throws Exception {
		var id = published(uploader);
		submitEdit(id, "ახალი");
		decide(editor, id, "return", "EDIT").andExpect(status().isNoContent());
		publicTitleIs(id, "სათაური");
		send(uploader, get("/my/materials/" + id)).andExpect(jsonPath("$.title").value("ახალი"))
				.andExpect(jsonPath("$.change.editComment").value("გაასწორეთ სათაური"));

		submitEdit(id, "მეორე");
		decide(editor, id, "reject", "EDIT").andExpect(status().isNoContent());
		publicTitleIs(id, "სათაური");
		// უარყოფილის შემდეგ ფორმაში ისევ საიტის ვერსიაა და შესწორება თავიდან იწყება.
		send(uploader, get("/my/materials/" + id)).andExpect(jsonPath("$.title").value("სათაური"))
				.andExpect(jsonPath("$.change.editStatus").value("REJECTED"));
		send(uploader, post("/my/materials/" + id + "/submit")).andExpect(status().isConflict());
		submitEdit(id, "მესამე");
		decide(boss, id, "approve", "EDIT").andExpect(status().isNoContent());
		publicTitleIs(id, "მესამე");
	}

	@Test
	void editorCannotDecideOwnEditAndOthersCannotTouchMaterial() throws Exception {
		var own = published(editor);
		edit(editor, own, "ახალი");
		send(editor, post("/my/materials/" + own + "/submit")).andExpect(status().isNoContent());
		inReview(editor);
		inReview(boss, "EDIT");
		decide(editor, own, "approve", "EDIT").andExpect(status().isNotFound());

		send(uploader, put("/my/materials/" + own).content(body("ა", "/c.jpg"))).andExpect(status().isNotFound());
		requestRemoval(uploader, own, "DELETE").andExpect(status().isNotFound());
		mvc.perform(post("/my/materials/" + own + "/removal").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"kind\":\"DELETE\"}")).andExpect(status().isUnauthorized());
	}

	@Test
	void onlyAdminDecidesRemovalAndMaterialStaysUntilThen() throws Exception {
		var id = published(uploader);
		requestRemoval(uploader, id, "DEACTIVATE").andExpect(status().isNoContent());
		publicTitleIs(id, "სათაური");
		inReview(editor);
		inReview(boss, "DEACTIVATE");
		send(editor, get("/review/materials/" + id)).andExpect(status().isNotFound());
		decide(editor, id, "approve", "DEACTIVATE").andExpect(status().isConflict());
		send(editor, get("/notifications")).andExpect(jsonPath("$.items[0].kind").value("MATERIAL_SUBMITTED"));

		// სანამ მოთხოვნა ელოდება, სხვა მოთხოვნა და შესწორება ვერ იგზავნება.
		requestRemoval(uploader, id, "DELETE").andExpect(status().isConflict());
		send(uploader, put("/my/materials/" + id).content(body("ა", "/c.jpg"))).andExpect(status().isConflict());

		decide(boss, id, "return", "DEACTIVATE").andExpect(status().isNoContent());
		publicTitleIs(id, "სათაური");
		send(uploader, get("/my/materials")).andExpect(jsonPath("$.items[0].change.removalComment").value("გაასწორეთ სათაური"));

		requestRemoval(uploader, id, "DEACTIVATE").andExpect(status().isNoContent());
		decide(boss, id, "approve", "DEACTIVATE").andExpect(status().isNoContent());
		mvc.perform(get("/materials/" + id)).andExpect(status().isNotFound());
		send(uploader, get("/my/materials")).andExpect(jsonPath("$.items[0].status").value("DEACTIVATED"))
				.andExpect(jsonPath("$.items[0].change.removal").value(nullValue()));
		requestRemoval(uploader, id, "DEACTIVATE").andExpect(status().isConflict());
	}

	@Test
	void approvedDeleteRemovesMaterialEverywhereButHistoryKeepsTitle() throws Exception {
		var id = published(uploader);
		submitEdit(id, "ახალი");
		requestRemoval(uploader, id, "DELETE").andExpect(status().isConflict());
		decide(boss, id, "return", "EDIT").andExpect(status().isNoContent());
		requestRemoval(uploader, id, "DELETE").andExpect(status().isNoContent());
		// გადამწყვეტი სხვა მოთხოვნას ხედავდა: შემთხვევით არაფერი იშლება.
		for (var kind : new String[] { "MATERIAL", "EDIT", "DEACTIVATE" }) {
			decide(boss, id, "approve", kind).andExpect(status().isConflict());
		}
		send(boss, post("/review/materials/" + id + "/approve")).andExpect(status().isConflict());
		decide(boss, id, "reject", "DELETE").andExpect(status().isConflict());

		decide(boss, id, "approve", "DELETE").andExpect(status().isNoContent());
		mvc.perform(get("/materials/" + id)).andExpect(status().isNotFound());
		send(uploader, get("/my/materials/" + id)).andExpect(status().isNotFound());
		send(boss, get("/admin/materials/" + id)).andExpect(status().isNotFound());
		send(boss, get("/admin/audit")).andExpect(jsonPath("$.items[0].action").value("MATERIAL_DELETED"))
				.andExpect(jsonPath("$.items[0].materialTitle").value("სათაური"));
		send(uploader, get("/notifications")).andExpect(jsonPath("$.items[0].kind").value("DELETE_APPROVED"));
	}

	@Test
	void authorDetailsStayInPanelAndFollowEditAndVersion() throws Exception {
		var student = body("სათაური", "/c.jpg").replace("\"role\":\"ოპერატორი\"",
				"\"role\":\"ოპერატორი\",\"kind\":\"STUDENT\",\"program\":\" ჟურნალისტიკა \",\"course\":3");
		var id = create(uploader, "/c.jpg");
		send(uploader, put("/my/materials/" + id).content(student)).andExpect(status().isOk())
				.andExpect(jsonPath("$.authors[0].program").value("ჟურნალისტიკა"));
		send(uploader, post("/my/materials/" + id + "/submit")).andExpect(status().isNoContent());
		send(editor, get("/review/materials/" + id)).andExpect(jsonPath("$.authors[0].kind").value("STUDENT"))
				.andExpect(jsonPath("$.authors[0].course").value(3));
		decide(editor, id, "approve", "MATERIAL").andExpect(status().isNoContent());

		for (var path : new String[] { "/materials/" + id, "/materials?author=ნინო", "/materials" }) {
			var json = mvc.perform(get(path)).andExpect(status().isOk()).andReturn().getResponse()
					.getContentAsString(StandardCharsets.UTF_8);
			assertTrue(json.contains(id));
			for (var hidden : new String[] { "ჟურნალისტიკა", "STUDENT", "course", "program" }) {
				assertFalse(json.contains(hidden), hidden + " in " + path);
			}
		}

		// ლექტორს პროგრამა და კურსი არ ენახება; მხოლოდ ამ ველის შეცვლაც შესწორებაა და ძველი ვერსია ინახება.
		send(uploader, put("/my/materials/" + id).content(student.replace("STUDENT", "LECTURER"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.authors[0].program").value(nullValue()))
				.andExpect(jsonPath("$.authors[0].course").value(nullValue()));
		send(uploader, post("/my/materials/" + id + "/submit")).andExpect(status().isNoContent());
		send(editor, get("/review/materials/" + id)).andExpect(jsonPath("$.changed").value("authors"));
		decide(editor, id, "approve", "EDIT").andExpect(status().isNoContent());
		entities.flush();
		entities.clear();
		send(boss, get("/admin/materials/" + id)).andExpect(jsonPath("$.authors[0].kind").value("LECTURER"));
		send(boss, get("/admin/materials/" + id + "/versions/1")).andExpect(jsonPath("$.authors[0].kind").value("STUDENT"))
				.andExpect(jsonPath("$.authors[0].program").value("ჟურნალისტიკა"));

		for (var bad : new String[] { student.replace(":3", ":7"), student.replace("STUDENT", "GUEST") }) {
			send(uploader, post("/my/materials").content(bad)).andExpect(status().isBadRequest());
		}
	}

	@Test
	void adminDeletesWithoutRequestInAnyStateButOnlyWithConfirmation() throws Exception {
		var draft = create(uploader, "");
		var pending = submitted(uploader);
		var rejected = submitted(uploader);
		decide(boss, rejected, "reject", "MATERIAL").andExpect(status().isNoContent());
		// გამოქვეყნებულს წინა ვერსია, გაგზავნილი შესწორება და დაბრუნებული მოთხოვნაც აქვს.
		var published = published(uploader);
		send(boss, put("/admin/materials/" + published).content(body("სხვა", "/c.jpg"))).andExpect(status().isOk());
		requestRemoval(uploader, published, "DELETE").andExpect(status().isNoContent());
		decide(boss, published, "return", "DELETE").andExpect(status().isNoContent());
		submitEdit(published, "ახალი");

		send(boss, delete("/admin/materials/" + published)).andExpect(status().is(422))
				.andExpect(jsonPath("$.code").value("CONFIRMATION_REQUIRED"));
		for (var other : new User[] { uploader, editor }) {
			send(other, delete("/admin/materials/" + published).param("confirm", "true")).andExpect(status().isForbidden());
		}
		publicTitleIs(published, "სხვა");

		for (var id : new String[] { draft, pending, rejected, published }) {
			send(boss, delete("/admin/materials/" + id).param("confirm", "true")).andExpect(status().isNoContent());
			entities.flush();
			entities.clear();
			send(boss, get("/admin/materials/" + id)).andExpect(status().isNotFound());
			send(uploader, get("/my/materials/" + id)).andExpect(status().isNotFound());
			send(uploader, get("/notifications")).andExpect(jsonPath("$.items[0].kind").value("DELETE_APPROVED"));
			send(boss, get("/admin/audit")).andExpect(jsonPath("$.items[0].action").value("MATERIAL_DELETED"));
		}
		mvc.perform(get("/materials/" + published)).andExpect(status().isNotFound());
		inReview(boss);
		send(boss, delete("/admin/materials/" + published).param("confirm", "true")).andExpect(status().isNotFound());
	}

	@Test
	void adminDeactivationFulfilsRequestAndRevokedRoleCancelsRequests() throws Exception {
		var first = published(uploader);
		requestRemoval(uploader, first, "DEACTIVATE").andExpect(status().isNoContent());
		send(boss, post("/admin/materials/" + first + "/deactivate")).andExpect(status().isNoContent());
		inReview(boss);
		send(uploader, get("/notifications")).andExpect(jsonPath("$.items[0].kind").value("DEACTIVATE_APPROVED"));

		submitEdit(published(uploader), "ახალი");
		requestRemoval(uploader, published(uploader), "DELETE").andExpect(status().isNoContent());
		inReview(boss, "EDIT", "DELETE");
		send(boss, post("/admin/users/" + uploader.getId() + "/revoke")).andExpect(status().isNoContent());
		inReview(boss);
		send(boss, get("/admin/materials")).andExpect(jsonPath("$.items[*].status", hasItems("PUBLISHED", "DEACTIVATED")));
	}
}
