package ge.seu.media.auth.google;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// TD-18.3: Google-ის პასუხში მოწმდება email_verified და დომენი; ახალი მომხმარებელი როლს ირჩევს და requested ხდება.
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class GoogleLoginTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	GoogleLoginHandler handler;

	@Autowired
	UserRepository users;

	private record Result(String location, MockHttpSession session) {
	}

	private Result returnFromGoogle(String subject, String email, boolean verified) throws Exception {
		Map<String, Object> claims = new HashMap<>();
		claims.put("sub", subject);
		claims.put("email", email);
		claims.put("email_verified", verified);
		claims.put("given_name", "ნინო");
		claims.put("family_name", "ბერიძე");
		var token = new OidcIdToken("id-token", Instant.now(), Instant.now().plusSeconds(60), claims);
		var google = new DefaultOidcUser(List.of(), token);
		var request = new MockHttpServletRequest();
		var session = new MockHttpSession();
		request.setSession(session);
		var response = new MockHttpServletResponse();
		handler.onSuccess(request, response, new OAuth2AuthenticationToken(google, List.of(), "google"));
		return new Result(response.getRedirectedUrl(), (MockHttpSession) request.getSession(false));
	}

	@Test
	void googleIsOffWithoutKeys() throws Exception {
		mvc.perform(get("/auth/options")).andExpect(jsonPath("$.google").value(false));
		mvc.perform(get("/oauth2/authorization/google")).andExpect(status().isNotFound());
	}

	@Test
	void onlyVerifiedSeuEmailPasses() throws Exception {
		assertThat(returnFromGoogle("g1", "nino@seu.edu.ge", false).location()).endsWith("/ge/login?google=domain");
		assertThat(returnFromGoogle("g2", "nino@gmail.com", true).location()).endsWith("/ge/login?google=domain");
		assertThat(returnFromGoogle("g3", "nino@seu.edu.ge.evil.com", true).location()).endsWith("/ge/login?google=domain");
		assertThat(users.findByGoogleSubject("g1")).isEmpty();
	}

	@Test
	void newUserChoosesRoleAndWaitsForAdmin() throws Exception {
		var first = returnFromGoogle("g-new", "Nino@SEU.edu.ge", true);
		assertThat(first.location()).endsWith("/ge/register/google");
		assertThat(users.findByEmail("nino@seu.edu.ge")).isEmpty();

		mvc.perform(get("/auth/google/pending").session(first.session()))
				.andExpect(jsonPath("$.email").value("nino@seu.edu.ge"))
				.andExpect(jsonPath("$.firstName").value("ნინო"));
		mvc.perform(post("/auth/google/complete").session(first.session()).with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"firstName\":\"ნინო\",\"lastName\":\"ბერიძე\",\"role\":\"UPLOADER\",\"acceptRules\":false}"))
				.andExpect(status().isBadRequest());
		mvc.perform(post("/auth/google/complete").session(first.session()).with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"firstName\":\"ნინო\",\"lastName\":\"ბერიძე\",\"role\":\"UPLOADER\",\"acceptRules\":true}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.state").value("REQUESTED"));
		var user = users.findByEmail("nino@seu.edu.ge").orElseThrow();
		assertThat(user.getGoogleSubject()).isEqualTo("g-new");
		assertThat(user.getPasswordHash()).isNull();

		// მეორედ: პირდაპირ შედის; დასრულების ბმული აღარ მუშაობს.
		assertThat(returnFromGoogle("g-new", "nino@seu.edu.ge", true).location()).endsWith("/ge/account");
		mvc.perform(get("/auth/google/pending").session(first.session())).andExpect(status().isNotFound());
	}

	@Test
	void existingAccountIsLinkedButUnconfirmedIsNotTrusted() throws Exception {
		var active = new User("active@seu.edu.ge", RoleState.ACTIVE);
		active.describe("ანა", "ლომიძე", Role.EDITOR);
		users.save(active);
		var signedIn = returnFromGoogle("g-active", "active@seu.edu.ge", true);
		assertThat(signedIn.location()).endsWith("/ge/account");
		assertThat(users.findByEmail("active@seu.edu.ge").orElseThrow().getGoogleSubject()).isEqualTo("g-active");
		mvc.perform(get("/auth/me").session(signedIn.session())).andExpect(jsonPath("$.role").value("EDITOR"));

		// ვიღაცამ ამ მეილზე პაროლით დაარეგისტრირა, მაგრამ არ დაუდასტურებია.
		var foreign = new User("taken@seu.edu.ge", RoleState.UNCONFIRMED);
		foreign.describe("უცხო", "პირი", Role.ADMIN);
		foreign.changePassword("hash-of-someone-else");
		users.save(foreign);
		var owner = returnFromGoogle("g-owner", "taken@seu.edu.ge", true);
		assertThat(owner.location()).endsWith("/ge/register/google");
		mvc.perform(post("/auth/google/complete").session(owner.session()).with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"firstName\":\"ლაშა\",\"lastName\":\"გელაშვილი\",\"role\":\"UPLOADER\",\"acceptRules\":true}"))
				.andExpect(jsonPath("$.role").value("UPLOADER"));
		var taken = users.findByEmail("taken@seu.edu.ge").orElseThrow();
		assertThat(taken.getPasswordHash()).isNull();
		assertThat(taken.getFirstName()).isEqualTo("ლაშა");
	}
}
