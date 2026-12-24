package ge.seu.media.history.dto;

import java.util.List;

public record HistoryPageResponse(List<HistoryResponse> items, int page, int totalPages) {
}
