package ge.seu.media.analytics.dto;

// თითო ამტვირთველი: დადასტურებული (ერთხელ მაინც გამოქვეყნებული), უარყოფილი და ყველა მასალა (TD-18.6).
public record AnalyticsRow(long userId, String firstName, String lastName, String email, long approved, long rejected,
		long total) {
}
