package ge.seu.media.analytics.dto;

import java.util.List;

public record AnalyticsPageResponse(List<AnalyticsRow> items, int page, int totalPages) {
}
