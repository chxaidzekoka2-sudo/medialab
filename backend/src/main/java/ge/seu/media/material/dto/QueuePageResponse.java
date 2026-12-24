package ge.seu.media.material.dto;

import java.util.List;

public record QueuePageResponse(List<QueueRow> items, int page, int totalPages, long totalItems) {
}
