package ge.seu.media.auth.dto;

import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;

public record MeResponse(String firstName, String lastName, String email, Role role, RoleState state,
		String profileCode) {

	public static MeResponse of(User user) {
		return new MeResponse(user.getFirstName(), user.getLastName(), user.getEmail(), user.getRole(),
				user.getRoleState(), user.getProfileCode());
	}
}
