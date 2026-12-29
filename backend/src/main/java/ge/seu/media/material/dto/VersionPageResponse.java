package ge.seu.media.material.dto;

import java.util.List;

public record VersionPageResponse(List<VersionRow> items, int page, int totalPages) {
}
