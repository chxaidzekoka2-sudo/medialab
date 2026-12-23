package ge.seu.media.material.dto;

import java.util.List;

public record AdminMaterialPageResponse(List<AdminMaterialRow> items, int page, int totalPages) {
}
