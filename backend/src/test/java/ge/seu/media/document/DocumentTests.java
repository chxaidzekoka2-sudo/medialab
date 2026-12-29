package ge.seu.media.document;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import ge.seu.media.auth.SignedIn;
import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class DocumentTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	private User boss;

	@BeforeEach
	void saveAdmin() {
		boss = save("boss@seu.edu.ge", Role.ADMIN);
	}

	private User save(String email, Role role) {
		var created = new User(email, RoleState.ACTIVE);
		created.describe("ანა", "ბერიძე", role);
		return users.save(created);
	}

	private static byte[] pdf() throws IOException {
		var output = new ByteArrayOutputStream();
		try (var document = new PDDocument()) {
			document.addPage(new PDPage());
			document.save(output);
		}
		return output.toByteArray();
	}

	private ResultActions upload(User as, String kind, byte[] bytes) throws Exception {
		return mvc.perform(multipart("/admin/documents").file(new MockMultipartFile("file", "x.pdf", "application/pdf", bytes))
				.param("kind", kind).with(SignedIn.as(as)).with(csrf()));
	}

	private String uploaded(String kind) throws Exception {
		var json = upload(boss, kind, pdf()).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		return JsonPath.read(json, "$.url");
	}

	private ResultActions open(String url) throws Exception {
		return mvc.perform(get(url.substring("/api".length())));
	}

	@Test
	void onlyLatestVersionIsPublic() throws Exception {
		var old = uploaded("RULES");
		open(old).andExpect(status().isOk()).andExpect(content().contentType("application/pdf"));

		var latest = uploaded("RULES");
		mvc.perform(get("/documents")).andExpect(status().isOk()).andExpect(jsonPath("$[*].url", contains(latest)))
				.andExpect(content().string(not(containsString("@"))));
		open(latest).andExpect(status().isOk());
		open(old).andExpect(status().isNotFound());

		var policy = uploaded("EDITORIAL_POLICY");
		mvc.perform(get("/documents")).andExpect(jsonPath("$[*].url", containsInAnyOrder(latest, policy)));
		open(latest).andExpect(status().isOk());
	}

	@Test
	void onlyAdminUploads() throws Exception {
		upload(save("nino@seu.edu.ge", Role.UPLOADER), "RULES", pdf()).andExpect(status().isForbidden());
		upload(save("gio@seu.edu.ge", Role.EDITOR), "RULES", pdf()).andExpect(status().isForbidden());
		mvc.perform(multipart("/admin/documents").file("file", pdf()).param("kind", "RULES").with(csrf()))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void rejectsWrongFilesAndKinds() throws Exception {
		upload(boss, "RULES", "<html/>".getBytes()).andExpect(status().is(415));
		upload(boss, "RULES", "%PDF-broken".getBytes()).andExpect(status().is(422));
		upload(boss, "RULES", new byte[10 * 1024 * 1024 + 1]).andExpect(status().is(413));
		upload(boss, "OTHER", pdf()).andExpect(status().isBadRequest());
		mvc.perform(get("/documents")).andExpect(content().json("[]"));
	}
}
