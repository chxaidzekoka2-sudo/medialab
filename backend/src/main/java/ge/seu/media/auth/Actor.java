package ge.seu.media.auth;

import ge.seu.media.user.Role;
import ge.seu.media.user.User;

// ვინ ასრულებს მოქმედებას. user ცარიელია მხოლოდ ტესტის მომხმარებლისთვის (ბაზაში არ არის).
public record Actor(User user, Role role, String name) {

	public Long userId() {
		return user == null ? null : user.getId();
	}

	public boolean isAdmin() {
		return role == Role.ADMIN;
	}

	public boolean canReview() {
		return role == Role.ADMIN || role == Role.EDITOR;
	}

	public boolean is(User other) {
		return user != null && other != null && user.getId().equals(other.getId());
	}
}
