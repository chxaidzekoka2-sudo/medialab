package ge.seu.media.auth.google;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

// გასაღებით: ღილაკი ჩანს და ბრაუზერი Google-ზე გადადის ჩვენი დაბრუნების მისამართით.
@SpringBootTest(properties = { "app.google.client-id=test-client", "app.google.client-secret=test-secret" })
@ActiveProfiles("test")
@AutoConfigureMockMvc
class GoogleEnabledTests {

	@Autowired
	MockMvc mvc;

	@Test
	void redirectsToGoogle() throws Exception {
		mvc.perform(get("/auth/options")).andExpect(jsonPath("$.google").value(true));
		mvc.perform(get("/oauth2/authorization/google"))
				.andExpect(status().is3xxRedirection())
				.andExpect(header().string("Location", allOf(startsWith("https://accounts.google.com/"),
						containsString("client_id=test-client"),
						containsString("redirect_uri=http://localhost:3000/api/login/oauth2/code/google"),
						containsString("scope=openid%20email%20profile"))));
	}
}
