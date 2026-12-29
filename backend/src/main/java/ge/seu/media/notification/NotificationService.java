package ge.seu.media.notification;

import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.Material;
import ge.seu.media.material.MaterialRepository;
import ge.seu.media.notification.dto.NotificationPageResponse;
import ge.seu.media.notification.dto.NotificationResponse;
import ge.seu.media.notification.dto.SummaryResponse;
import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

	private static final Duration FAILURES_SHOWN_FOR = Duration.ofDays(7);

	private final NotificationRepository notifications;
	private final UserRepository users;
	private final MaterialRepository materials;

	public NotificationService(NotificationRepository notifications, UserRepository users,
			MaterialRepository materials) {
		this.notifications = notifications;
		this.users = users;
		this.materials = materials;
	}

	// MANDATORY: შეტყობინება იმავე ტრანზაქციაში იწერება, რომელშიც თვითონ მოქმედება.
	@Transactional(propagation = Propagation.MANDATORY)
	public void decisionNeeded(Material material, NotificationKind kind) {
		var deciders = kind.isForAdmin() ? List.of(Role.ADMIN) : List.of(Role.EDITOR, Role.ADMIN);
		users.findByRoleStateAndRoleIn(RoleState.ACTIVE, deciders).stream()
				.filter(reviewer -> !material.isCreatedBy(reviewer.getId()))
				.forEach(reviewer -> notifications.save(Notification.aboutMaterial(reviewer, kind, material)));
	}

	// საკუთარ გადაწყვეტილებაზე შეტყობინება არ იქმნება.
	@Transactional(propagation = Propagation.MANDATORY)
	public void materialDecided(Material material, NotificationKind kind, long deciderId) {
		if (material.getCreatedBy() != null && !material.isCreatedBy(deciderId)) {
			notifications.save(Notification.aboutMaterial(material.getCreatedBy(), kind, material));
		}
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void roleRequested(User person) {
		users.findByRoleStateAndRoleIn(RoleState.ACTIVE, List.of(Role.ADMIN))
				.forEach(admin -> notifications.save(
						Notification.aboutRole(admin, NotificationKind.ROLE_REQUESTED, person)));
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void roleDecided(User person, NotificationKind kind) {
		notifications.save(Notification.aboutRole(person, kind, person));
	}

	// ახალი პირველია.
	@Transactional(readOnly = true)
	public NotificationPageResponse list(long userId, Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id").descending());
		var page = notifications.findByUserId(userId, request);
		return new NotificationPageResponse(page.map(NotificationResponse::of).getContent(), page.getNumber(),
				page.getTotalPages());
	}

	// რაოდენობები პანელისთვის; რისი უფლებაც მომხმარებელს არ აქვს, ნულია.
	@Transactional(readOnly = true)
	public SummaryResponse summary(long userId) {
		var role = users.findById(userId).orElseThrow(NotFoundException::new).getRole();
		var admin = role == Role.ADMIN;
		return new SummaryResponse(notifications.countByUserIdAndReadAtIsNull(userId),
				role == Role.UPLOADER ? 0 : materials.countPending(userId, admin),
				admin ? users.countByRoleState(RoleState.REQUESTED) : 0,
				admin ? notifications.countByEmailStatusAndCreatedAtAfter(EmailStatus.FAILED,
						Instant.now().minus(FAILURES_SHOWN_FOR)) : 0);
	}

	@Transactional
	public void read(long userId, long id) {
		notifications.markRead(id, userId, Instant.now());
	}

	@Transactional
	public void readAll(long userId) {
		notifications.markAllRead(userId, Instant.now());
	}
}
