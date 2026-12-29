package ge.seu.media.auth;

import ge.seu.media.audit.AuditAction;
import ge.seu.media.audit.AuditService;
import ge.seu.media.user.EmailDomain;
import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// სანამ აქტიური ადმინი არ არსებობს, ADMIN_EMAIL ხდება ადმინი. სხვა შემთხვევაში არაფერი იცვლება.
@Component
public class FirstAdmin implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(FirstAdmin.class);

	private final UserRepository users;
	private final EmailDomain domain;
	private final Passwords passwords;
	private final TokenService tokens;
	private final LinkSender links;
	private final AuditService audit;
	private final String email;
	private final String password;

	public FirstAdmin(UserRepository users, EmailDomain domain, Passwords passwords, TokenService tokens,
			LinkSender links, AuditService audit, @Value("${app.first-admin.email}") String email,
			@Value("${app.first-admin.password}") String password) {
		this.users = users;
		this.domain = domain;
		this.passwords = passwords;
		this.tokens = tokens;
		this.links = links;
		this.audit = audit;
		this.email = EmailDomain.normalize(email);
		this.password = password;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (email.isEmpty() || users.existsByRoleAndRoleState(Role.ADMIN, RoleState.ACTIVE)) {
			return;
		}
		if (!domain.allows(email)) {
			throw new IllegalStateException("ADMIN_EMAIL must be an address of the allowed domain");
		}
		var user = users.findByEmail(email).orElseGet(() -> new User(email, RoleState.ACTIVE));
		user.describe("პირველი", "ადმინისტრატორი", Role.ADMIN);
		user.changeState(RoleState.ACTIVE);
		// ADMIN_PASSWORD-ის გარეშე პაროლი ბმულით დაყენდება.
		user.changePassword(password.isEmpty() ? null : passwords.hash(password));
		users.save(user);
		audit.recordSystem(AuditAction.ADDED, user);
		if (password.isEmpty()) {
			links.sendReset(user, tokens.issue(user, TokenKind.RESET));
		}
		log.info("შეიქმნა პირველი ადმინისტრატორი");
	}
}
