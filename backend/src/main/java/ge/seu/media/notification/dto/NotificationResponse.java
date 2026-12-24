package ge.seu.media.notification.dto;

import ge.seu.media.history.HistoryAction;
import java.time.Instant;

public record NotificationResponse(long id, HistoryAction action, String materialPublicId, String materialTitle,
		String comment, Instant createdAt, boolean read) {
}
