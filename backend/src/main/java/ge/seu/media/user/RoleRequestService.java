package ge.seu.media.user;

import ge.seu.media.audit.AuditAction;
import ge.seu.media.audit.AuditService;
import ge.seu.media.error.ConflictException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.notification.NotificationKind;
import ge.seu.media.notification.NotificationService;
import ge.seu.media.user.dto.RoleRequestPageResponse;
import ge.seu.media.user.dto.RoleRequestResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// რეგისტრაციის მოთხოვნები: მხოლოდ მეილდადასტურებული (REQUESTED) მომხმარებლები.
@Service
public class RoleRequestService {

	private final UserRepository users;
	private final AuditService audit;
	private final NotificationService notifications;

	public RoleRequestService(UserRepository users, AuditService audit, NotificationService notifications) {
		this.users = users;
		this.audit = audit;
		this.notifications = notifications;
	}

	// ძველი მოთხოვნა პირველია.
	@Transactional(readOnly = true)
	public RoleRequestPageResponse list(Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id"));
		var page = users.findByRoleState(RoleState.REQUESTED, request);
		var rows = page.map(u -> new RoleRequestResponse(u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(),
				u.getRole()));
		return new RoleRequestPageResponse(rows.getContent(), page.getNumber(), page.getTotalPages());
	}

	@Transactional
	public void approve(long id, long adminId) {
		decide(id, RoleState.ACTIVE, AuditAction.APPROVED, adminId);
	}

	@Transactional
	public void reject(long id, long adminId) {
		decide(id, RoleState.REJECTED, AuditAction.REJECTED, adminId);
	}

	// როლი თავიდან აირჩევა და ისევ ადმინის დამტკიცებას ელოდება.
	@Transactional
	public void requestAgain(long userId, Role role) {
		var user = users.findForUpdate(userId).orElseThrow(NotFoundException::new);
		if (user.getRoleState() != RoleState.REJECTED && user.getRoleState() != RoleState.REVOKED) {
			throw new ConflictException();
		}
		user.describe(user.getFirstName(), user.getLastName(), role);
		user.changeState(RoleState.REQUESTED);
		audit.record(userId, AuditAction.REQUESTED, user);
		notifications.roleRequested(user);
	}

	private void decide(long id, RoleState decision, AuditAction action, long adminId) {
		var user = users.findForUpdate(id).orElseThrow(NotFoundException::new);
		if (user.getRoleState() != RoleState.REQUESTED) {
			throw new ConflictException();
		}
		user.changeState(decision);
		audit.record(adminId, action, user);
		notifications.roleDecided(user,
				decision == RoleState.ACTIVE ? NotificationKind.ROLE_APPROVED : NotificationKind.ROLE_REJECTED);
	}
}
