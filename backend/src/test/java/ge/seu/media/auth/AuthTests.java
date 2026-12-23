package ge.seu.media.auth;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest(properties = { "app.test-login.enabled=true", "app.test-login.username=tester",
		"app.test-login.password=test-only-password" })
@ActiveProfiles("test")
@AutoConfigureMockMvc
class AuthTests {

	@Autowired
	MockMvc mvc;

	private static MockHttpServletRequestBuilder login(String password) {
		return post("/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"tester\",\"password\":\"" + password + "\"}");
	}

	@Test
	void loginOpensSessionAndLogoutClosesIt() throws Exception {
		var session = (MockHttpSession) mvc.perform(login("test-only-password").with(csrf()))
				.andExpect(status().isOk())
				.andReturn().getRequest().getSession(false);

		mvc.perform(get("/auth/me").session(session)).andExpect(jsonPath("$.username").value("tester"));
		mvc.perform(post("/auth/logout").session(session).with(csrf())).andExpect(status().isNoContent());
		mvc.perform(get("/auth/me").session(session)).andExpect(status().isUnauthorized());
	}

	@Test
	void rejectsWrongPasswordEmptyFieldsAndMissingCsrf() throws Exception {
		mvc.perform(login("wrong-password").with(csrf())).andExpect(status().isUnauthorized());
		mvc.perform(login("").with(csrf())).andExpect(status().isBadRequest());
		mvc.perform(login("test-only-password")).andExpect(status().is4xxClientError());
		mvc.perform(get("/auth/me")).andExpect(status().isUnauthorized());
		mvc.perform(get("/admin/anything")).andExpect(status().isUnauthorized());
	}
}
