package ge.seu.media.auth;

import ge.seu.media.error.EmailNotConfirmedException;
import ge.seu.media.user.EmailDomain;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.UUID;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

	private final UserRepository users;
	private final Passwords passwords;
	private final RateLimiter limiter;
	private final SecurityContextRepository contexts;
	private final CsrfTokenRepository csrfTokens;
	// არარსებულ მეილზეც პაროლი მოწმდება, რომ პასუხის დრო ერთნაირი იყოს.
	private final String dummyHash;

	public LoginService(UserRepository users, Passwords passwords, RateLimiter limiter,
			SecurityContextRepository contexts, CsrfTokenRepository csrfTokens, PasswordEncoder encoder) {
		this.users = users;
		this.passwords = passwords;
		this.limiter = limiter;
		this.contexts = contexts;
		this.csrfTokens = csrfTokens;
		this.dummyHash = encoder.encode(UUID.randomUUID().toString());
	}

	public User login(String email, String password, HttpServletRequest request, HttpServletResponse response) {
		var normalized = EmailDomain.normalize(email);
		limiter.check("login", normalized, request.getRemoteAddr());

		var user = users.findByEmail(normalized).filter(found -> found.getPasswordHash() != null);
		boolean correct = passwords.matches(password, user.map(User::getPasswordHash).orElse(dummyHash));
		if (user.isEmpty() || !correct) {
			throw new BadCredentialsException("wrong email or password");
		}
		if (user.get().getRoleState() == RoleState.UNCONFIRMED) {
			throw new EmailNotConfirmedException();
		}
		limiter.forget("login", normalized);

		// შესვლის შემდეგ სესიის და CSRF-ის ძველი ნიშნები აღარ გამოდგება.
		// სესია თავიდან იქმნება, რომ მისი მაქსიმალური ვადაც ამ შესვლიდან ითვლებოდეს.
		var old = request.getSession(false);
		if (old != null) {
			old.invalidate();
		}
		var context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(AccountPrincipal.authentication(user.get()));
		SecurityContextHolder.setContext(context);
		contexts.saveContext(context, request, response);
		csrfTokens.saveToken(null, request, response);
		return user.get();
	}
}
