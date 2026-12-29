package ge.seu.media.auth;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

import ge.seu.media.user.User;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

// ტესტის მოთხოვნა ბაზაში შენახული მომხმარებლის სახელით.
public final class SignedIn {

	private SignedIn() {
	}

	public static RequestPostProcessor as(User user) {
		return authentication(AccountPrincipal.authentication(user));
	}
}
