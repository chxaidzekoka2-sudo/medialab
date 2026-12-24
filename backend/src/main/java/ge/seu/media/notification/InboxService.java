package ge.seu.media.notification;

import ge.seu.media.auth.Actor;
import ge.seu.media.material.MaterialRepository;
import ge.seu.media.notification.dto.InboxResponse;
import ge.seu.media.notification.dto.NotificationPageResponse;
import ge.seu.media.notification.dto.NotificationResponse;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.UserRepository;
import java.time.Instant;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// მომხმარებელი მხოლოდ საკუთარ შეტყობინებებს ხედავს.
@Service
public class InboxService {

	private final NotificationRepository notifications;
	private final MaterialRepository materials;
	private final UserRepository users;

	public InboxService(NotificationRepository notifications, MaterialRepository materials, UserRepository users) {
		this.notifications = notifications;
		this.materials = materials;
		this.users = users;
	}

	@Transactional(readOnly = true)
	public InboxResponse counts(Actor actor) {
		var unread = actor.user() == null ? 0 : notifications.countByUserAndReadAtIsNull(actor.user());
		var one = PageRequest.of(0, 1);
		var review = actor.canReview()
				? materials.findReviewQueue(actor.isAdmin() ? null : actor.userId(), one).getTotalElements()
				: 0;
		var removals = actor.isAdmin() ? materials.findRemovalRequests(one).getTotalElements() : 0;
		var roles = actor.isAdmin() ? users.findByRoleState(RoleState.REQUESTED, one).getTotalElements() : 0;
		return new InboxResponse(unread, review, removals, roles);
	}

	@Transactional(readOnly = true)
	public NotificationPageResponse list(Pageable pageable, Actor actor) {
		if (actor.user() == null) {
			return new NotificationPageResponse(java.util.List.of(), 0, 0);
		}
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
				Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
		var page = notifications.findByUser(actor.user(), request).map(n -> new NotificationResponse(n.getId(),
				n.getAction(), n.getMaterialPublicId(), n.getMaterialTitle(), n.getComment(), n.getCreatedAt(),
				n.getReadAt() != null));
		return new NotificationPageResponse(page.getContent(), page.getNumber(), page.getTotalPages());
	}

	@Transactional
	public void readAll(Actor actor) {
		if (actor.user() != null) {
			var now = Instant.now();
			notifications.findByUserAndReadAtIsNull(actor.user()).forEach(n -> n.markRead(now));
		}
	}
}
