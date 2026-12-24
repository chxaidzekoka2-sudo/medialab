package ge.seu.media.auth.google;

import ge.seu.media.auth.SessionSignIn;
import ge.seu.media.auth.dto.MeResponse;
import ge.seu.media.auth.google.dto.GoogleCompleteRequest;
import ge.seu.media.auth.google.dto.GooglePendingResponse;
import ge.seu.media.auth.google.dto.LoginOptionsResponse;
import ge.seu.media.error.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GoogleController {

	private final ObjectProvider<ClientRegistrationRepository> registrations;
	private final GoogleAccountService accounts;
	private final SessionSignIn sessions;

	public GoogleController(ObjectProvider<ClientRegistrationRepository> registrations, GoogleAccountService accounts,
			SessionSignIn sessions) {
		this.registrations = registrations;
		this.accounts = accounts;
		this.sessions = sessions;
	}

	// ფორმა Google-ის ღილაკს მხოლოდ მაშინ აჩვენებს, როცა გასაღები არის.
	@GetMapping("/auth/options")
	public LoginOptionsResponse options() {
		return new LoginOptionsResponse(registrations.getIfAvailable() != null);
	}

	@GetMapping("/auth/google/pending")
	public GooglePendingResponse pending(HttpServletRequest request) {
		var profile = pending(request, false);
		return new GooglePendingResponse(profile.email(), profile.firstName(), profile.lastName());
	}

	@PostMapping("/auth/google/complete")
	public MeResponse complete(@Valid @RequestBody GoogleCompleteRequest body, HttpServletRequest request,
			HttpServletResponse response) {
		var user = accounts.complete(pending(request, true), body);
		sessions.signIn(user, request, response);
		return MeResponse.of(user);
	}

	private static GoogleProfile pending(HttpServletRequest request, boolean remove) {
		var session = request.getSession(false);
		if (session == null || !(session.getAttribute(GoogleLoginHandler.PENDING) instanceof GoogleProfile profile)) {
			throw new NotFoundException();
		}
		if (remove) {
			session.removeAttribute(GoogleLoginHandler.PENDING);
		}
		return profile;
	}
}
