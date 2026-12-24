package ge.seu.media.user.dto;

import java.util.List;

public record RoleRequestPageResponse(List<RoleRequestResponse> items, int page, int totalPages) {
}
