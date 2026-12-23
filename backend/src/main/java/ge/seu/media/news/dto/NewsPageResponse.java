package ge.seu.media.news.dto;

import java.util.List;

public record NewsPageResponse(List<NewsResponse> items, int page, long totalItems, int totalPages) {
}
