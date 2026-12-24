package ge.seu.media.auth;

import ge.seu.media.user.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.stereotype.Component;

// სესიაში შესვლა (პაროლით ან Google-ით): ძველი სესიისა და CSRF-ის ნიშნები აღარ გამოდგება.
@Component
public class SessionSignIn {

	private final SecurityContextRepository contexts;
	private final CsrfTokenRepository csrfTokens;

	public SessionSignIn(SecurityContextRepository contexts, CsrfTokenRepository csrfTokens) {
		this.contexts = contexts;
		this.csrfTokens = csrfTokens;
	}

	public void signIn(User user, HttpServletRequest request, HttpServletResponse response) {
		request.getSession(true);
		request.changeSessionId();
		var context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(AccountPrincipal.authentication(user));
		SecurityContextHolder.setContext(context);
		contexts.saveContext(context, request, response);
		csrfTokens.saveToken(null, request, response);
	}

	// სესიაში მხოლოდ დროებითი მონაცემი რჩება (მაგ. Google-ის რეგისტრაციის დასრულებამდე).
	public void signOut(HttpServletRequest request, HttpServletResponse response) {
		var empty = SecurityContextHolder.createEmptyContext();
		SecurityContextHolder.setContext(empty);
		contexts.saveContext(empty, request, response);
	}
}
