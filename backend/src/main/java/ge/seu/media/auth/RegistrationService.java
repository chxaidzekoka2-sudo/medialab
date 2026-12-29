package ge.seu.media.auth;

import ge.seu.media.audit.AuditAction;
import ge.seu.media.audit.AuditService;
import ge.seu.media.auth.dto.RegisterRequest;
import ge.seu.media.error.EmailDomainException;
import ge.seu.media.notification.NotificationService;
import ge.seu.media.user.EmailDomain;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RegistrationService {

	private final UserRepository users;
	private final EmailDomain domain;
	private final Passwords passwords;
	private final TokenService tokens;
	private final LinkSender links;
	private final RateLimiter limiter;
	private final AuditService audit;
	private final NotificationService notifications;

	public RegistrationService(UserRepository users, EmailDomain domain, Passwords passwords, TokenService tokens,
			LinkSender links, RateLimiter limiter, AuditService audit, NotificationService notifications) {
		this.users = users;
		this.domain = domain;
		this.passwords = passwords;
		this.tokens = tokens;
		this.links = links;
		this.limiter = limiter;
		this.audit = audit;
		this.notifications = notifications;
	}

	// პასუხი ყოველთვის ერთნაირია: არ ვამხელთ, უკვე რეგისტრირებულია თუ არა მეილი.
	public void register(RegisterRequest request, String address) {
		var email = EmailDomain.normalize(request.email());
		if (!domain.allows(email)) {
			throw new EmailDomainException();
		}
		limiter.check("register", email, address);
		var hash = passwords.hash(request.password());

		var user = users.findByEmail(email).orElseGet(() -> new User(email, RoleState.UNCONFIRMED));
		if (user.getRoleState() != RoleState.UNCONFIRMED) {
			// ანგარიში უკვე არსებობს: მფლობელს პაროლის აღდგენის ბმული მიუვა, სხვა არაფერი იცვლება.
			links.sendReset(user, tokens.issue(user, TokenKind.RESET));
			return;
		}
		// დაუდასტურებელი ანგარიში ახალი მონაცემით გადაიწერება და ძველი ბმული უქმდება.
		user.describe(request.firstName().strip(), request.lastName().strip(), request.role());
		user.changePassword(hash);
		user.acceptRules();
		users.save(user);
		links.sendConfirmation(user, tokens.issue(user, TokenKind.CONFIRM));
	}

	// პაროლიც სავალდებულოა: სხვის მიერ ამ მეილზე შევსებული რეგისტრაცია მფლობელმა ვერ დაადასტუროს.
	public void confirm(String token, String password, String address) {
		var found = tokens.require(token, TokenKind.CONFIRM);
		var user = found.getUser();
		limiter.check("confirm", user.getEmail(), address);
		if (!passwords.matches(password, user.getPasswordHash())) {
			throw new BadCredentialsException("wrong password");
		}
		found.use();
		if (user.getRoleState() == RoleState.UNCONFIRMED) {
			user.confirmEmail();
			audit.record(user.getId(), AuditAction.REQUESTED, user);
			notifications.roleRequested(user);
		}
	}
}
