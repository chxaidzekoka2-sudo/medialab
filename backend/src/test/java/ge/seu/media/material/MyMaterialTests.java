package ge.seu.media.material;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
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
class MyMaterialTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	private User nino;
	private User gio;
	private User boss;

	@BeforeEach
	void saveUsers() {
		nino = save("nino@seu.edu.ge", Role.UPLOADER, RoleState.ACTIVE);
		gio = save("gio@seu.edu.ge", Role.EDITOR, RoleState.ACTIVE);
		boss = save("boss@seu.edu.ge", Role.ADMIN, RoleState.ACTIVE);
	}

	private User save(String email, Role role, RoleState state) {
		var created = new User(email, state);
		created.describe("ნინო", "ბერიძე", role);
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
		var json = send(as, post("/my/materials").content(body("ჩემი", cover))).andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("DRAFT")).andReturn().getResponse().getContentAsString();
		return JsonPath.read(json, "$.publicId");
	}

	@Test
	void othersMaterialDoesNotExistForUploaderOrEditor() throws Exception {
		var mine = create(nino, "/c.jpg");
		var other = create(gio, "/c.jpg");

		send(nino, get("/my/materials")).andExpect(jsonPath("$.items[*].publicId", contains(mine)));
		send(gio, get("/my/materials")).andExpect(jsonPath("$.items[*].publicId", contains(other)));
		for (var path : new String[] { "/my/materials/" + other, "/my/materials/unknown000" }) {
			send(nino, get(path)).andExpect(status().isNotFound());
			send(nino, put(path).content(body("სხვისი", "/c.jpg"))).andExpect(status().isNotFound());
			send(nino, post(path + "/submit")).andExpect(status().isNotFound());
		}
		send(gio, get("/my/materials/" + mine)).andExpect(status().isNotFound());
		send(gio, get("/my/materials/" + other)).andExpect(jsonPath("$.title").value("ჩემი"))
				.andExpect(jsonPath("$.status").value("DRAFT"));
	}

	@Test
	void submittedMaterialIsLockedAndNotPublic() throws Exception {
		var id = create(nino, "");
		send(nino, post("/my/materials/" + id + "/submit")).andExpect(status().is(422));
		send(nino, put("/my/materials/" + id).content(body("სრული", "/c.jpg"))).andExpect(status().isOk());
		send(nino, post("/my/materials/" + id + "/submit")).andExpect(status().isNoContent());

		send(nino, get("/my/materials/" + id)).andExpect(jsonPath("$.status").value("PENDING"));
		send(nino, put("/my/materials/" + id).content(body("გვიან", "/c.jpg"))).andExpect(status().isConflict());
		send(nino, post("/my/materials/" + id + "/submit")).andExpect(status().isConflict());
		mvc.perform(get("/materials/" + id)).andExpect(status().isNotFound());

		// გამოქვეყნებულის ცვლილება მხოლოდ შესწორებად ინახება: საიტზე ძველი ვერსია რჩება.
		send(boss, post("/admin/materials/" + id + "/publish")).andExpect(status().isNoContent());
		send(nino, put("/my/materials/" + id).content(body("გვიან", "/c.jpg"))).andExpect(status().isOk());
		mvc.perform(get("/materials/" + id)).andExpect(jsonPath("$.material.title").value("სრული"));
	}

	@Test
	void uploaderCannotPublishAndPeopleWithoutRoleCannotUpload() throws Exception {
		var id = create(nino, "/c.jpg");
		send(nino, post("/admin/materials/" + id + "/publish")).andExpect(status().isForbidden());

		for (var state : new RoleState[] { RoleState.REQUESTED, RoleState.REJECTED, RoleState.REVOKED }) {
			var other = save(state + "@seu.edu.ge", Role.UPLOADER, state);
			send(other, get("/my/materials")).andExpect(status().isForbidden());
			send(other, post("/my/materials").content(body("ა", ""))).andExpect(status().isForbidden());
			mvc.perform(multipart("/files").file(new MockMultipartFile("file", new byte[1])).param("kind", "COVER")
					.with(SignedIn.as(other)).with(csrf())).andExpect(status().isForbidden());
		}
		mvc.perform(get("/my/materials")).andExpect(status().isUnauthorized());
	}

	@Test
	void revokingRoleReturnsPendingToDraft() throws Exception {
		var pending = create(nino, "/c.jpg");
		send(nino, post("/my/materials/" + pending + "/submit")).andExpect(status().isNoContent());
		var untouched = create(gio, "/c.jpg");
		send(gio, post("/my/materials/" + untouched + "/submit")).andExpect(status().isNoContent());

		send(boss, post("/admin/users/" + nino.getId() + "/revoke")).andExpect(status().isNoContent());

		send(boss, get("/admin/materials/" + pending)).andExpect(jsonPath("$.status").value("DRAFT"));
		send(boss, get("/admin/materials/" + untouched)).andExpect(jsonPath("$.status").value("PENDING"));
		send(boss, get("/admin/materials")).andExpect(jsonPath("$.items", hasSize(2)));
	}

	@Test
	void draftFileIsVisibleOnlyToItsOwnerAndAdmin() throws Exception {
		var image = new ByteArrayOutputStream();
		ImageIO.write(new BufferedImage(1200, 675, BufferedImage.TYPE_INT_RGB), "jpg", image);
		var json = mvc.perform(multipart("/files").file(new MockMultipartFile("file", image.toByteArray()))
				.param("kind", "COVER").with(SignedIn.as(nino)).with(csrf()))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		String url = JsonPath.read(json, "$.url");
		create(nino, url);

		var path = url.substring("/api".length());
		send(nino, get(path)).andExpect(status().isOk());
		send(boss, get(path)).andExpect(status().isOk());
		send(gio, get(path)).andExpect(status().isNotFound());
		mvc.perform(get(path)).andExpect(status().isNotFound());
	}
}
