package ge.seu.media.notification.dto;

// failedEmails: ბოლო 7 დღეში საბოლოოდ ვერგაგზავნილი წერილები.
public record SummaryResponse(long unread, long reviews, long roleRequests, long failedEmails) {
}
