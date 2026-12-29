package ge.seu.media.audit.dto;

import java.util.List;

public record AuditPageResponse(List<AuditResponse> items, int page, int totalPages) {
}
