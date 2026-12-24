package ge.seu.media.auth;

import ge.seu.media.user.EmailDomain;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PasswordResetService {

	private final UserRepository users;
	private final Passwords passwords;
	private final TokenService tokens;
	private final LinkSender links;
	private final RateLimiter limiter;

	public PasswordResetService(UserRepository users, Passwords passwords, TokenService tokens, LinkSender links,
			RateLimiter limiter) {
		this.users = users;
		this.passwords = passwords;
		this.tokens = tokens;
		this.links = links;
		this.limiter = limiter;
	}

	// არარსებულ ან დაუდასტურებელ მეილზე არაფერი იგზავნება, პასუხი კი იგივეა.
	public void forgot(String email, String address) {
		var normalized = EmailDomain.normalize(email);
		limiter.check("forgot", normalized, address);
		users.findByEmail(normalized)
				.filter(user -> user.getRoleState() != RoleState.UNCONFIRMED)
				.ifPresent(user -> links.sendReset(user, tokens.issue(user, TokenKind.RESET)));
	}

	public void reset(String token, String password) {
		var found = tokens.require(token, TokenKind.RESET);
		found.getUser().changePassword(passwords.hash(password));
		found.use();
	}
}
