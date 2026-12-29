package ge.seu.media.material.dto;

import java.util.List;

public record ReviewPageResponse(List<ReviewRow> items, int page, int totalPages) {
}
