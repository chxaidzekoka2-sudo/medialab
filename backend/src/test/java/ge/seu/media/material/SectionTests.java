package ge.seu.media.material;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

// BRD 9, TD-2.19, TD-8.17: ადმინი ცვლის განყოფილების სახელს, ბრენდს, რიგს და ლოგოს.
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class SectionTests {

	private static final String LOGO = "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 10 10\"><rect width=\"10\" height=\"10\"/></svg>";

	@Autowired
	MockMvc mvc;

	private ResultActions logo(String svg, String role) throws Exception {
		return mvc.perform(multipart("/panel/files")
				.file(new MockMultipartFile("file", "logo.svg", "image/svg+xml", svg.getBytes(StandardCharsets.UTF_8)))
				.param("kind", "LOGO").with(user("u").roles(role)).with(csrf()));
	}

	private ResultActions edit(String role, String body) throws Exception {
		return mvc.perform(put("/admin/sections/TV").with(user("u").roles(role)).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content(body));
	}

	@Test
	void adminRenamesSectionAndSetsLogo() throws Exception {
		String url = JsonPath.read(logo(LOGO, "ADMIN").andExpect(status().isCreated()).andReturn().getResponse()
				.getContentAsString(), "$.url");
		edit("ADMIN", """
				{"brand":"SEU Television","nameGe":"ნახე","position":9,"logoUrl":"%s"}
				""".formatted(url)).andExpect(status().isOk());

		mvc.perform(get("/sections"))
				.andExpect(jsonPath("$[-1].code").value("TV"))
				.andExpect(jsonPath("$[-1].brand").value("SEU Television"))
				.andExpect(jsonPath("$[-1].nameGe").value("ნახე"))
				.andExpect(jsonPath("$[-1].logoUrl").value(url));
		mvc.perform(get("/materials").param("section", "TV")).andExpect(status().isOk());
		mvc.perform(get(url.substring("/api".length())))
				.andExpect(status().isOk())
				.andExpect(header().string("Content-Security-Policy", Matchers.containsString("sandbox")));
	}

	@Test
	void rejectsActiveSvgAndNonAdmins() throws Exception {
		logo("<svg xmlns=\"http://www.w3.org/2000/svg\"><script>alert(1)</script></svg>", "ADMIN").andExpect(status().is(415));
		logo("<svg xmlns=\"http://www.w3.org/2000/svg\" onload=\"alert(1)\"></svg>", "ADMIN").andExpect(status().is(415));
		logo(LOGO, "EDITOR").andExpect(status().isForbidden());
		logo("x".repeat(1024 * 1024 + 1), "ADMIN").andExpect(status().is(413));
		edit("EDITOR", "{\"brand\":\"x\",\"nameGe\":\"x\",\"position\":1,\"logoUrl\":\"\"}").andExpect(status().isForbidden());
		edit("ADMIN", "{\"brand\":\"x\",\"nameGe\":\"x\",\"position\":1,\"logoUrl\":\"https://evil.example/x.svg\"}")
				.andExpect(status().isBadRequest());
	}
}
