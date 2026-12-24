package ge.seu.media.auth;

import ge.seu.media.user.Role;
import ge.seu.media.user.UserRepository;
import java.util.Arrays;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

// მიმდინარე მომხმარებელი და მისი აქტიური როლი (CurrentAccountFilter-მა უკვე ბაზიდან წაიკითხა).
@Component
public class CurrentActor {

	private final UserRepository users;

	public CurrentActor(UserRepository users) {
		this.users = users;
	}

	public Actor get() {
		var auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null) {
			throw new AccessDeniedException("no role");
		}
		var role = auth.getAuthorities().stream()
				.map(a -> a.getAuthority().replaceFirst("^ROLE_", ""))
				.flatMap(name -> Arrays.stream(Role.values()).filter(r -> r.name().equals(name)))
				.findFirst()
				.orElseThrow(() -> new AccessDeniedException("no role"));
		if (auth.getPrincipal() instanceof AccountPrincipal principal) {
			var user = users.findById(principal.userId()).orElseThrow(() -> new AccessDeniedException("no user"));
			return new Actor(user, role, user.getFirstName() + " " + user.getLastName());
		}
		return new Actor(null, role, auth.getName());
	}
}
