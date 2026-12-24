package ge.seu.media.document;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.io.ByteArrayOutputStream;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// BRD 11, TD-18.8: ადმინი ტვირთავს წესებს და სარედაქციო პოლიტიკას; ბმული საჯაროა.
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class DocumentTests {

	@Autowired
	MockMvc mvc;

	private String uploadPdf() throws Exception {
		var output = new ByteArrayOutputStream();
		try (var document = new PDDocument()) {
			document.addPage(new PDPage());
			document.save(output);
		}
		var json = mvc.perform(multipart("/panel/files")
				.file(new MockMultipartFile("file", "rules.pdf", "application/pdf", output.toByteArray()))
				.param("kind", "DOCUMENT").with(user("boss").roles("ADMIN")).with(csrf()))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		return JsonPath.read(json, "$.url");
	}

	@Test
	void adminPublishesRulesForEveryone() throws Exception {
		mvc.perform(get("/documents")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
		var url = uploadPdf();
		mvc.perform(get(url.substring("/api".length()))).andExpect(status().isNotFound());

		mvc.perform(put("/admin/documents/RULES").with(user("boss").roles("ADMIN")).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content("{\"url\":\"" + url + "\"}"))
				.andExpect(status().isOk());
		mvc.perform(get("/documents")).andExpect(jsonPath("$[0].code").value("RULES"))
				.andExpect(jsonPath("$[0].url").value(url));
		mvc.perform(get(url.substring("/api".length()))).andExpect(status().isOk());

		mvc.perform(delete("/admin/documents/RULES").with(user("boss").roles("ADMIN")).with(csrf()))
				.andExpect(status().isNoContent());
		mvc.perform(get("/documents")).andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void onlyAdminAndOnlyOurPdf() throws Exception {
		var body = "{\"url\":\"https://example.com/x.pdf\"}";
		mvc.perform(put("/admin/documents/RULES").with(user("boss").roles("ADMIN")).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
		mvc.perform(put("/admin/documents/RULES").with(user("ed").roles("EDITOR")).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content("{\"url\":\"" + uploadPdf() + "\"}"))
				.andExpect(status().isForbidden());
	}
}
