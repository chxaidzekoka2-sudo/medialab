package ge.seu.media.notification.dto;

import ge.seu.media.notification.Notification;
import ge.seu.media.notification.NotificationKind;
import java.time.Instant;

public record NotificationResponse(long id, NotificationKind kind, String materialPublicId, String materialTitle,
		String personName, Instant createdAt, boolean read) {

	public static NotificationResponse of(Notification n) {
		return new NotificationResponse(n.getId(), n.getKind(), n.getMaterialPublicId(), n.getMaterialTitle(),
				n.getPersonName(), n.getCreatedAt(), n.getReadAt() != null);
	}
}
