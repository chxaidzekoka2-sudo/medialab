package ge.seu.media.auth.google;

import ge.seu.media.auth.SessionSignIn;
import ge.seu.media.user.EmailDomain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;

// Google-იდან დაბრუნება: მეილი დადასტურებული და ზუსტად SEU-ს დომენის უნდა იყოს (TD-18.3).
@Component
public class GoogleLoginHandler {

	static final String PENDING = "googlePending";
	private static final Logger log = LoggerFactory.getLogger(GoogleLoginHandler.class);

	private final GoogleAccountService accounts;
	private final SessionSignIn sessions;
	private final EmailDomain domain;
	private final String appUrl;

	public GoogleLoginHandler(GoogleAccountService accounts, SessionSignIn sessions, EmailDomain domain,
			@Value("${app.url}") String appUrl) {
		this.accounts = accounts;
		this.sessions = sessions;
		this.domain = domain;
		this.appUrl = appUrl;
	}

	public void onSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
			throws IOException {
		// OAuth2-ის ნიშანი სესიაში არ რჩება: შესვლა მხოლოდ ჩვენი ანგარიშით ხდება.
		sessions.signOut(request, response);
		if (!(authentication.getPrincipal() instanceof OidcUser google) || google.getEmail() == null) {
			response.sendRedirect(appUrl + "/ge/login?google=failed");
			return;
		}
		var email = EmailDomain.normalize(google.getEmail());
		if (!Boolean.TRUE.equals(google.getEmailVerified()) || !domain.allows(email)) {
			response.sendRedirect(appUrl + "/ge/login?google=domain");
			return;
		}
		var profile = new GoogleProfile(google.getSubject(), email, google.getGivenName(), google.getFamilyName());
		var user = accounts.signIn(profile);
		if (user.isPresent()) {
			sessions.signIn(user.get(), request, response);
			response.sendRedirect(appUrl + "/ge/account");
			return;
		}
		request.getSession(true).setAttribute(PENDING, profile);
		response.sendRedirect(appUrl + "/ge/register/google");
	}

	public void onFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
			throws IOException {
		log.warn("Google login failed: {}", e.getMessage());
		response.sendRedirect(appUrl + "/ge/login?google=failed");
	}
}
