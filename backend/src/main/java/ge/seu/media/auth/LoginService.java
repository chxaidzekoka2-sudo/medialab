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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

	private final UserRepository users;
	private final Passwords passwords;
	private final RateLimiter limiter;
	private final SessionSignIn sessions;
	// არარსებულ მეილზეც პაროლი მოწმდება, რომ პასუხის დრო ერთნაირი იყოს.
	private final String dummyHash;

	public LoginService(UserRepository users, Passwords passwords, RateLimiter limiter,
			SessionSignIn sessions, PasswordEncoder encoder) {
		this.users = users;
		this.passwords = passwords;
		this.limiter = limiter;
		this.sessions = sessions;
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
		sessions.signIn(user.get(), request, response);
		return user.get();
	}
}
