package ge.seu.media.notification.dto;

import java.util.List;

public record NotificationPageResponse(List<NotificationResponse> items, int page, int totalPages) {
}
