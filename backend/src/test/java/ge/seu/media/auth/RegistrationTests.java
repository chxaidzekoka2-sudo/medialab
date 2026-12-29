package ge.seu.media.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class RegistrationTests {

	private static final String PASSWORD = "correct-password";

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository users;

	// წერილის ნაცვლად ბმულის ნიშანს ვიჭერთ.
	@MockitoBean
	LinkSender links;

	private ResultActions send(String path, String json) throws Exception {
		return mvc.perform(post(path).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private ResultActions register(String email, String password, String role) throws Exception {
		return send("/auth/register", """
				{"firstName":"ნინო","lastName":"ბერიძე","email":"%s","password":"%s","role":"%s","acceptRules":true}
				""".formatted(email, password, role));
	}

	private ResultActions login(String email, String password) throws Exception {
		return send("/auth/login", "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password));
	}

	private ResultActions withToken(String path, String token, String password) throws Exception {
		return send(path, "{\"token\":\"%s\",\"password\":\"%s\"}".formatted(token, password));
	}

	private String confirmationToken(String email) {
		var token = ArgumentCaptor.forClass(String.class);
		verify(links, org.mockito.Mockito.atLeastOnce())
				.sendConfirmation(argThat((User user) -> user.getEmail().equals(email)), token.capture());
		return token.getValue();
	}

	@Test
	void onlyExactSeuDomainCanRegister() throws Exception {
		for (var email : new String[] { "a@gmail.com", "a@seu.edu.ge.example.com", "a@sub.seu.edu.ge", "a@@seu.edu.ge" }) {
			register(email, PASSWORD, "UPLOADER").andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.code").value("EMAIL_DOMAIN"));
		}
		register("short@seu.edu.ge", "1234567", "UPLOADER").andExpect(status().isBadRequest());
	}

	@Test
	void chosenRoleGivesNothingUntilAdminApproves() throws Exception {
		register("Nino@SEU.edu.ge", PASSWORD, "ADMIN").andExpect(status().isAccepted());
		var user = users.findByEmail("nino@seu.edu.ge").orElseThrow();
		assertEquals(RoleState.UNCONFIRMED, user.getRoleState());
		login("nino@seu.edu.ge", PASSWORD).andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("EMAIL_NOT_CONFIRMED"));
		login("nino@seu.edu.ge", "wrong-password").andExpect(status().isUnauthorized());

		var token = confirmationToken("nino@seu.edu.ge");
		withToken("/auth/confirm", token, "wrong-password").andExpect(status().isUnauthorized());
		withToken("/auth/confirm", token, PASSWORD).andExpect(status().isNoContent());
		withToken("/auth/confirm", token, PASSWORD).andExpect(status().isBadRequest());
		assertEquals(RoleState.REQUESTED, user.getRoleState());

		var session = (MockHttpSession) login("nino@seu.edu.ge", PASSWORD).andExpect(status().isOk())
				.andExpect(jsonPath("$.state").value("REQUESTED"))
				.andReturn().getRequest().getSession(false);
		mvc.perform(get("/admin/materials").session(session)).andExpect(status().isForbidden());

		// დადასტურება მაშინვე მოქმედებს, ხელახალი შესვლის გარეშე; ჩამორთმევაც.
		user.changeState(RoleState.ACTIVE);
		mvc.perform(get("/admin/materials").session(session)).andExpect(status().isOk());
		user.changeState(RoleState.REVOKED);
		mvc.perform(get("/admin/materials").session(session)).andExpect(status().isForbidden());

		mvc.perform(post("/auth/logout").session(session).with(csrf())).andExpect(status().isNoContent());
		mvc.perform(get("/auth/me").session(session)).andExpect(status().isUnauthorized());
	}

	@Test
	void repeatedRegistrationDoesNotTouchConfirmedAccountOrRevealIt() throws Exception {
		var existing = new User("taken@seu.edu.ge", RoleState.ACTIVE);
		existing.describe("გიო", "კაპანაძე", Role.UPLOADER);
		users.save(existing);

		register("taken@seu.edu.ge", "attacker-password", "ADMIN").andExpect(status().isAccepted());

		assertEquals(Role.UPLOADER, existing.getRole());
		assertEquals(null, existing.getPasswordHash());
		verify(links).sendReset(argThat((User user) -> user.getEmail().equals("taken@seu.edu.ge")), any());
	}

	@Test
	void passwordResetWorksOnceAndClosesOldSessions() throws Exception {
		register("reset@seu.edu.ge", PASSWORD, "UPLOADER").andExpect(status().isAccepted());
		withToken("/auth/confirm", confirmationToken("reset@seu.edu.ge"), PASSWORD).andExpect(status().isNoContent());
		var session = (MockHttpSession) login("reset@seu.edu.ge", PASSWORD).andReturn().getRequest().getSession(false);

		send("/auth/forgot", "{\"email\":\"nobody@seu.edu.ge\"}").andExpect(status().isAccepted());
		send("/auth/forgot", "{\"email\":\"reset@seu.edu.ge\"}").andExpect(status().isAccepted());
		var token = ArgumentCaptor.forClass(String.class);
		verify(links).sendReset(any(), token.capture());

		withToken("/auth/reset", token.getValue(), "short").andExpect(status().isBadRequest());
		withToken("/auth/reset", token.getValue(), "new-password").andExpect(status().isNoContent());
		withToken("/auth/reset", token.getValue(), "other-password").andExpect(status().isBadRequest());

		mvc.perform(get("/auth/me").session(session)).andExpect(status().isUnauthorized());
		login("reset@seu.edu.ge", PASSWORD).andExpect(status().isUnauthorized());
		login("reset@seu.edu.ge", "new-password").andExpect(status().isOk());
	}

	// იგივე სესია, თითქოს ადრე შექმნილი.
	private static MockHttpSession aged(MockHttpSession session, Duration age) {
		var created = Instant.now().minus(age).toEpochMilli();
		var old = new MockHttpSession() {
			@Override
			public long getCreationTime() {
				return created;
			}
		};
		session.getAttributeNames().asIterator().forEachRemaining(name -> old.setAttribute(name, session.getAttribute(name)));
		return old;
	}

	@Test
	void sessionEndsAfterSevenDaysAndNewLoginStartsAnew() throws Exception {
		register("week@seu.edu.ge", PASSWORD, "UPLOADER").andExpect(status().isAccepted());
		withToken("/auth/confirm", confirmationToken("week@seu.edu.ge"), PASSWORD).andExpect(status().isNoContent());
		var session = (MockHttpSession) login("week@seu.edu.ge", PASSWORD).andReturn().getRequest().getSession(false);

		var sixDays = aged(session, Duration.ofDays(6));
		mvc.perform(get("/auth/me").session(sixDays)).andExpect(status().isOk());
		var expired = aged(session, Duration.ofDays(7).plusMinutes(1));
		mvc.perform(get("/auth/me").session(expired)).andExpect(status().isUnauthorized());
		assertTrue(expired.isInvalid());

		var renewed = mvc.perform(post("/auth/login").session(sixDays).with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"week@seu.edu.ge\",\"password\":\"" + PASSWORD + "\"}"))
				.andExpect(status().isOk()).andReturn().getRequest().getSession(false);
		assertTrue(sixDays.isInvalid());
		assertNotSame(sixDays, renewed);
	}

	@Test
	void apiDescriptionIsOnlyForAdministrator() throws Exception {
		for (var path : new String[] { "/docs", "/v3/api-docs", "/swagger-ui/index.html" }) {
			mvc.perform(get(path)).andExpect(status().isUnauthorized());
			mvc.perform(get(path).with(user("u").roles("EDITOR"))).andExpect(status().isForbidden());
			mvc.perform(get(path).with(user("boss").roles("ADMIN"))).andExpect(status().is(path.equals("/docs") ? 302 : 200));
		}
	}

	@Test
	void tooManyWrongPasswordsAreBlocked() throws Exception {
		for (int i = 0; i < 10; i++) {
			login("brute@seu.edu.ge", "wrong-password").andExpect(status().isUnauthorized());
		}
		login("brute@seu.edu.ge", "wrong-password").andExpect(status().isTooManyRequests());
	}

	@Test
	void requestsWithoutCsrfAreRejected() throws Exception {
		mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"a@seu.edu.ge\",\"password\":\"whatever-long\"}"))
				.andExpect(status().is4xxClientError());
		mvc.perform(get("/auth/me")).andExpect(status().isUnauthorized());
		mvc.perform(get("/admin/anything")).andExpect(status().isUnauthorized());
	}
}
