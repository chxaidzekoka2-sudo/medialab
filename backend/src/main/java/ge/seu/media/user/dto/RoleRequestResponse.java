package ge.seu.media.user.dto;

import ge.seu.media.user.Role;

public record RoleRequestResponse(long id, String firstName, String lastName, String email, Role role) {
}
