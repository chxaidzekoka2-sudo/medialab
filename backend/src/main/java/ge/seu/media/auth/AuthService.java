package ge.seu.media.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

	private final AuthenticationManager authenticationManager;
	private final SecurityContextRepository contexts;
	private final CsrfTokenRepository csrfTokens;

	public AuthService(AuthenticationManager authenticationManager, SecurityContextRepository contexts,
			CsrfTokenRepository csrfTokens) {
		this.authenticationManager = authenticationManager;
		this.contexts = contexts;
		this.csrfTokens = csrfTokens;
	}

	public String login(String username, String password, HttpServletRequest request, HttpServletResponse response) {
		var authentication = authenticationManager
				.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(username, password));

		// შესვლის შემდეგ სესიის და CSRF-ის ძველი ნიშნები აღარ გამოდგება.
		request.getSession(true);
		request.changeSessionId();
		var context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(authentication);
		SecurityContextHolder.setContext(context);
		contexts.saveContext(context, request, response);
		csrfTokens.saveToken(null, request, response);
		return authentication.getName();
	}
}
