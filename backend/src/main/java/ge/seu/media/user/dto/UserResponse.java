package ge.seu.media.user.dto;

import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;

public record UserResponse(long id, String firstName, String lastName, String email, Role role, RoleState state) {
}
