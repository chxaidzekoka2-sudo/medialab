package ge.seu.media.file;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import ge.seu.media.auth.AccountPrincipal;
import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class FileTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcClient jdbc;

	@Autowired
	UserRepository users;

	private static byte[] image(int width, int height, String format) throws IOException {
		var output = new ByteArrayOutputStream();
		ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), format, output);
		return output.toByteArray();
	}

	private ResultActions upload(byte[] bytes, String kind, String role) throws Exception {
		return mvc.perform(multipart("/panel/files").file(new MockMultipartFile("file", "../../x.jpg", "image/jpeg", bytes))
				.param("kind", kind).with(user("u").roles(role)).with(csrf()));
	}

	@Test
	void uploadedFileIsPublicOnlyWhilePublishedMaterialUsesIt() throws Exception {
		var json = upload(image(1200, 675, "png"), "COVER", "ADMIN").andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		String url = JsonPath.read(json, "$.url");
		var path = url.substring("/api".length());

		mvc.perform(get(path)).andExpect(status().isNotFound());
		mvc.perform(get(path).with(user("boss").roles("ADMIN")))
				.andExpect(status().isOk()).andExpect(content().contentType("image/jpeg"));

		jdbc.sql("""
				insert into material (public_id, section_code, title, description, academic_year, semester, status, published_at, cover_url)
				values ('filetest01', 'TV', 'ა', 'ა', 2026, 'FALL', 'PUBLISHED', now(), ?)
				""").param(url).update();
		mvc.perform(get(path)).andExpect(status().isOk());
	}

	// ამტვირთველის მონახაზის ფაილს ხედავს თვითონ და რედაქტორი; სხვა ამტვირთველი და სტუმარი – ვერა.
	@Test
	void draftFileIsVisibleToOwnerAndReviewersOnly() throws Exception {
		var owner = users.save(person("owner@seu.edu.ge"));
		var stranger = users.save(person("stranger@seu.edu.ge"));
		var json = mvc.perform(multipart("/panel/files")
				.file(new MockMultipartFile("file", "x.jpg", "image/jpeg", image(1200, 675, "jpg")))
				.param("kind", "COVER").with(authentication(AccountPrincipal.authentication(owner))).with(csrf()))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		String url = JsonPath.read(json, "$.url");
		var path = url.substring("/api".length());
		jdbc.sql("""
				insert into material (public_id, section_code, title, description, academic_year, semester, status, cover_url, created_by)
				values ('filetest02', 'TV', 'ა', 'ა', 2026, 'FALL', 'DRAFT', ?, ?)
				""").params(url, owner.getId()).update();

		mvc.perform(get(path).with(authentication(AccountPrincipal.authentication(owner)))).andExpect(status().isOk());
		mvc.perform(get(path).with(user("ed").roles("EDITOR"))).andExpect(status().isOk());
		mvc.perform(get(path).with(authentication(AccountPrincipal.authentication(stranger)))).andExpect(status().isNotFound());
		mvc.perform(get(path)).andExpect(status().isNotFound());
	}

	private static User person(String email) {
		var user = new User(email, RoleState.ACTIVE);
		user.describe("ნინო", "ბერიძე", Role.UPLOADER);
		return user;
	}

	@Test
	void acceptsRealPdfAndRejectsEverythingElse() throws Exception {
		var output = new ByteArrayOutputStream();
		try (var document = new PDDocument()) {
			document.addPage(new PDPage());
			document.save(output);
		}
		upload(output.toByteArray(), "PDF", "ADMIN").andExpect(status().isCreated());
		upload("%PDF-broken".getBytes(), "PDF", "ADMIN").andExpect(status().is(422));
		upload("<svg/>".getBytes(), "PDF", "ADMIN").andExpect(status().is(415));
		upload("<svg/>".getBytes(), "COVER", "ADMIN").andExpect(status().is(415));
		upload(image(1600, 900, "gif"), "COVER", "ADMIN").andExpect(status().is(415));
		upload(image(1199, 800, "jpg"), "COVER", "ADMIN").andExpect(status().is(422));
		upload(image(900, 1600, "jpg"), "PHOTO", "ADMIN").andExpect(status().isCreated());
		upload(new byte[5 * 1024 * 1024 + 1], "COVER", "ADMIN").andExpect(status().is(413));
		upload(image(1600, 900, "jpg"), "COVER", "UPLOADER").andExpect(status().isCreated());
		upload(image(1600, 900, "jpg"), "NEWS", "UPLOADER").andExpect(status().isForbidden());
		upload(output.toByteArray(), "DOCUMENT", "EDITOR").andExpect(status().isForbidden());
		upload(output.toByteArray(), "DOCUMENT", "ADMIN").andExpect(status().isCreated());
		upload(new byte[10 * 1024 * 1024 + 1], "DOCUMENT", "ADMIN").andExpect(status().is(413));
	}
}
