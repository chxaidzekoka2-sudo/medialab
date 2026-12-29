package ge.seu.media.user;

import ge.seu.media.audit.AuditAction;
import ge.seu.media.audit.AuditService;
import ge.seu.media.auth.LinkSender;
import ge.seu.media.auth.TokenKind;
import ge.seu.media.auth.TokenService;
import ge.seu.media.error.ConflictException;
import ge.seu.media.error.EmailDomainException;
import ge.seu.media.error.EmailTakenException;
import ge.seu.media.error.LastAdminException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.MyMaterialService;
import ge.seu.media.user.dto.AddUserRequest;
import ge.seu.media.user.dto.UserPageResponse;
import ge.seu.media.user.dto.UserResponse;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserService {

	// მოლოდინში მყოფები „მოთხოვნების“ სიაშია.
	private static final List<RoleState> LISTED = List.of(RoleState.ACTIVE, RoleState.REJECTED, RoleState.REVOKED);

	private final UserRepository users;
	private final EmailDomain domain;
	private final TokenService tokens;
	private final LinkSender links;
	private final AuditService audit;
	private final MyMaterialService materials;

	public AdminUserService(UserRepository users, EmailDomain domain, TokenService tokens, LinkSender links,
			AuditService audit, MyMaterialService materials) {
		this.users = users;
		this.domain = domain;
		this.tokens = tokens;
		this.links = links;
		this.audit = audit;
		this.materials = materials;
	}

	@Transactional(readOnly = true)
	public UserPageResponse list(Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
				Sort.by("lastName", "firstName", "id"));
		var page = users.findByRoleStateIn(LISTED, request);
		var rows = page.map(u -> new UserResponse(u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(),
				u.getRole(), u.getRoleState()));
		return new UserPageResponse(rows.getContent(), page.getNumber(), page.getTotalPages());
	}

	// დამტკიცება არ სჭირდება; პაროლს მომხმარებელი მეილზე მიღებული ბმულით აყენებს.
	@Transactional
	public void add(AddUserRequest request, long adminId) {
		var email = EmailDomain.normalize(request.email());
		if (!domain.allows(email)) {
			throw new EmailDomainException();
		}
		var user = users.findByEmail(email).orElseGet(() -> new User(email, RoleState.UNCONFIRMED));
		if (user.getRoleState() != RoleState.UNCONFIRMED) {
			throw new EmailTakenException();
		}
		user.describe(request.firstName().strip(), request.lastName().strip(), request.role());
		// დაუდასტურებელი რეგისტრაციის პაროლი უქმდება: ის შეიძლება სხვის მიერ იყოს ჩაწერილი.
		user.changePassword(null);
		user.changeState(RoleState.ACTIVE);
		users.save(user);
		audit.record(adminId, AuditAction.ADDED, user);
		links.sendInvitation(user, tokens.issue(user, TokenKind.RESET));
	}

	@Transactional
	public void revoke(long id, long adminId) {
		var admins = users.findActiveAdminsForUpdate();
		var user = find(id);
		if (user.getRoleState() != RoleState.ACTIVE) {
			throw new ConflictException();
		}
		if (user.getRole() == Role.ADMIN && admins.size() == 1) {
			throw new LastAdminException();
		}
		user.changeState(RoleState.REVOKED);
		materials.withdrawPending(id);
		audit.record(adminId, AuditAction.REVOKED, user);
	}

	// უარყოფილს ან გაუქმებულს თავისი როლი უბრუნდება.
	@Transactional
	public void restore(long id, long adminId) {
		var user = find(id);
		if (user.getRoleState() != RoleState.REJECTED && user.getRoleState() != RoleState.REVOKED) {
			throw new ConflictException();
		}
		user.changeState(RoleState.ACTIVE);
		audit.record(adminId, AuditAction.RESTORED, user);
	}

	private User find(long id) {
		return users.findForUpdate(id).orElseThrow(NotFoundException::new);
	}
}
