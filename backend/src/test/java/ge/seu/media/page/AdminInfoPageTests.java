package ge.seu.media.page;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class AdminInfoPageTests {

	@Autowired
	MockMvc mvc;

	private static MockHttpServletRequestBuilder save(String code, String enTitle, String role) {
		return put("/admin/pages/" + code).with(user("u").roles(role)).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content("""
						{"ge":{"title":"შესახებ","body":"ტექსტი"},"en":{"title":"%s","body":"Text"}}
						""".formatted(enTitle));
	}

	@Test
	void savesBothLanguagesAndShowsThemPublicly() throws Exception {
		mvc.perform(save("about", "About", "ADMIN")).andExpect(status().isNoContent());
		mvc.perform(save("about", "About us", "ADMIN")).andExpect(status().isNoContent());

		mvc.perform(get("/pages/about")).andExpect(jsonPath("$.title").value("შესახებ"));
		mvc.perform(get("/pages/about?locale=en")).andExpect(jsonPath("$.title").value("About us"));
	}

	@Test
	void rejectsEmptyTextUnknownPageAndOtherRoles() throws Exception {
		mvc.perform(save("contact", " ", "ADMIN")).andExpect(status().isBadRequest());
		mvc.perform(get("/pages/contact")).andExpect(status().isNotFound());
		mvc.perform(save("secret", "About", "ADMIN")).andExpect(status().isNotFound());
		mvc.perform(save("about", "About", "UPLOADER")).andExpect(status().isForbidden());
		mvc.perform(get("/admin/pages/about")).andExpect(status().isUnauthorized());
	}
}
