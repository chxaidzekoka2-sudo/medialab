package ge.seu.media.analytics.dto;

// approved: დადასტურებული მასალები, rejected: საბოლოოდ უარყოფილი. შესწორებები და დაბრუნებები არ ითვლება.
public record AnalyticsRow(long id, String firstName, String lastName, String email, long approved, long rejected) {
}
