package ge.seu.media.file;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class EditFileAccessTests {

	private static final String COMMENT = "{\"comment\":\" გაასწორეთ სათაური \"}";

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	@Autowired
	FileAccess files;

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

	@Test
	void editFilesAreHiddenUntilApproved() throws Exception {
		var id = published(uploader);
		edit(uploader, id, "ახალი");
		users.flush();
		assertFalse(files.allows("/new.jpg", null, false));
		assertTrue(files.allows("/new.jpg", uploader.getId(), false));
		assertFalse(files.allows("/new.jpg", editor.getId(), true));
		send(uploader, post("/my/materials/" + id + "/submit")).andExpect(status().isNoContent());
		users.flush();
		assertTrue(files.allows("/new.jpg", editor.getId(), true));
		decide(editor, id, "approve", "EDIT").andExpect(status().isNoContent());
		users.flush();
		assertTrue(files.allows("/new.jpg", null, false));
		assertFalse(files.allows("/c.jpg", null, false));
	}
}
