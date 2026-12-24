package ge.seu.media.user.dto;

import java.util.List;

public record UserPageResponse(List<UserResponse> items, int page, int totalPages) {
}
