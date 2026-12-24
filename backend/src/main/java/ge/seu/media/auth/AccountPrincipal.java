package ge.seu.media.auth;

import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticatedPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

// სესიაში შენახული მომხმარებელი. passwordHash საჭიროა, რომ პაროლის შეცვლამ ძველი სესიები დახუროს.
public record AccountPrincipal(long userId, String email, String passwordHash)
		implements AuthenticatedPrincipal, Serializable {

	@Override
	public String getName() {
		return email;
	}

	public static Authentication authentication(User user) {
		var principal = new AccountPrincipal(user.getId(), user.getEmail(), user.getPasswordHash());
		var authorities = user.getRoleState() == RoleState.ACTIVE
				? List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
				: List.<SimpleGrantedAuthority>of();
		return UsernamePasswordAuthenticationToken.authenticated(principal, null, authorities);
	}

	boolean stillValid(User user) {
		return Objects.equals(passwordHash, user.getPasswordHash());
	}

	@Override
	public String toString() {
		return "AccountPrincipal[userId=" + userId + "]";
	}
}
