package ge.seu.media.user.dto;

import ge.seu.media.user.Role;
import jakarta.validation.constraints.NotNull;

public record RoleAgainRequest(@NotNull Role role) {
}
