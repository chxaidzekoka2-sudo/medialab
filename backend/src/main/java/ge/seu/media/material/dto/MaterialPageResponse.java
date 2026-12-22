package ge.seu.media.material.dto;

import java.util.List;

public record MaterialPageResponse(List<MaterialResponse> items, int page, int size, long totalItems, int totalPages) {
}
