package ge.seu.media.material;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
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
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class MaterialReviewTests {

	private static final String COMMENT = "{\"comment\":\" გაასწორეთ სათაური \"}";

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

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

	private ResultActions decide(User as, String id, String decision) throws Exception {
		return send(as, post("/review/materials/" + id + "/" + decision).content(COMMENT));
	}

	@Test
	void editorSeesOthersSubmittedMaterialsOnly() throws Exception {
		var others = submitted(uploader);
		var own = submitted(editor);
		var draft = create(uploader, "/c.jpg");

		send(editor, get("/review/materials")).andExpect(jsonPath("$.items[*].publicId", contains(others)))
				.andExpect(jsonPath("$.items[0].creatorName").value("ნინო ბერიძე"));
		send(boss, get("/review/materials")).andExpect(jsonPath("$.items[*].publicId", containsInAnyOrder(others, own)));
		send(editor, get("/review/materials/" + others)).andExpect(status().isOk())
				.andExpect(jsonPath("$.detail.material.title").value("სათაური"));
		for (var hidden : new String[] { own, draft }) {
			send(editor, get("/review/materials/" + hidden)).andExpect(status().isNotFound());
		}
	}

	@Test
	void editorCannotDecideOwnMaterialAndUploaderCannotDecideAtAll() throws Exception {
		var own = submitted(editor);
		var others = submitted(uploader);

		for (var decision : new String[] { "approve", "return", "reject" }) {
			decide(editor, own, decision).andExpect(status().isNotFound());
			decide(uploader, others, decision).andExpect(status().isForbidden());
		}
		send(uploader, get("/review/materials")).andExpect(status().isForbidden());
		mvc.perform(get("/review/materials")).andExpect(status().isUnauthorized());
		decide(boss, own, "approve").andExpect(status().isNoContent());
	}

	@Test
	void approvedMaterialIsPublicAndDecidedOnlyOnce() throws Exception {
		var id = submitted(uploader);
		mvc.perform(get("/materials/" + id)).andExpect(status().isNotFound());

		decide(editor, id, "approve").andExpect(status().isNoContent());

		mvc.perform(get("/materials/" + id)).andExpect(status().isOk());
		decide(boss, id, "approve").andExpect(status().isConflict());
		decide(boss, id, "reject").andExpect(status().isConflict());
	}

	@Test
	void returnedMaterialCanBeFixedAndSentAgain() throws Exception {
		var id = submitted(uploader);
		send(editor, post("/review/materials/" + id + "/return").content("{\"comment\":\"  \"}"))
				.andExpect(status().isBadRequest());
		decide(editor, id, "return").andExpect(status().isNoContent());

		send(uploader, get("/my/materials/" + id)).andExpect(jsonPath("$.status").value("RETURNED"))
				.andExpect(jsonPath("$.decisionComment").value("გაასწორეთ სათაური"));
		send(uploader, put("/my/materials/" + id).content(body("ახალი", "/c.jpg"))).andExpect(status().isOk());
		send(uploader, post("/my/materials/" + id + "/submit")).andExpect(status().isNoContent());
		decide(editor, id, "approve").andExpect(status().isNoContent());
		mvc.perform(get("/materials/" + id)).andExpect(jsonPath("$.material.title").value("ახალი"));

		send(boss, get("/admin/audit")).andExpect(jsonPath("$.items[*].action", contains("MATERIAL_APPROVED",
				"MATERIAL_SUBMITTED", "MATERIAL_EDITED", "MATERIAL_RETURNED", "MATERIAL_SUBMITTED", "MATERIAL_ADDED")))
				.andExpect(jsonPath("$.items[0].actorName").value("გიო ბერიძე"))
				.andExpect(jsonPath("$.items[0].materialTitle").value("ახალი"))
				.andExpect(jsonPath("$.items[5].materialTitle").value("სათაური"));
	}

	@Test
	void rejectionIsFinal() throws Exception {
		var id = submitted(uploader);
		decide(editor, id, "reject").andExpect(status().isNoContent());

		send(uploader, get("/my/materials/" + id)).andExpect(jsonPath("$.status").value("REJECTED"))
				.andExpect(jsonPath("$.decisionComment").value("გაასწორეთ სათაური"));
		send(uploader, put("/my/materials/" + id).content(body("ახალი", "/c.jpg"))).andExpect(status().isConflict());
		send(uploader, post("/my/materials/" + id + "/submit")).andExpect(status().isConflict());
		send(boss, post("/admin/materials/" + id + "/publish")).andExpect(status().isConflict());
		mvc.perform(get("/materials/" + id)).andExpect(status().isNotFound());
	}

	@Test
	void editorSeesFilesOnlyWhileMaterialIsPending() throws Exception {
		var image = new ByteArrayOutputStream();
		ImageIO.write(new BufferedImage(1200, 675, BufferedImage.TYPE_INT_RGB), "jpg", image);
		var json = mvc.perform(multipart("/files").file(new MockMultipartFile("file", image.toByteArray()))
				.param("kind", "COVER").with(SignedIn.as(uploader)).with(csrf()))
				.andReturn().getResponse().getContentAsString();
		String url = JsonPath.read(json, "$.url");
		var path = url.substring("/api".length());
		var other = save("other@seu.edu.ge", "ლუკა", Role.UPLOADER);

		var id = create(uploader, url);
		send(editor, get(path)).andExpect(status().isNotFound());
		send(uploader, post("/my/materials/" + id + "/submit")).andExpect(status().isNoContent());
		// ფაილის უფლება SQL-ით მოწმდება: ტესტის საერთო ტრანზაქციაში ცვლილება ჯერ ბაზაში უნდა ჩაიწეროს.
		users.flush();
		send(editor, get(path)).andExpect(status().isOk());
		send(other, get(path)).andExpect(status().isNotFound());
		decide(editor, id, "reject").andExpect(status().isNoContent());
		users.flush();
		send(editor, get(path)).andExpect(status().isNotFound());
	}
}
