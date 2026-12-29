package ge.seu.media.auth;

import ge.seu.media.user.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

// უფლებები ყოველ მოთხოვნაზე ბაზიდან იკითხება: ჩამორთმეული როლი მაშინვე წყვეტს მოქმედებას.
public class CurrentAccountFilter extends OncePerRequestFilter {

	private final UserRepository users;
	private final Duration sessionMaxAge;

	public CurrentAccountFilter(UserRepository users, Duration sessionMaxAge) {
		this.users = users;
		this.sessionMaxAge = sessionMaxAge;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		var current = SecurityContextHolder.getContext().getAuthentication();
		if (current != null && current.getPrincipal() instanceof AccountPrincipal principal) {
			var session = request.getSession(false);
			var user = users.findById(principal.userId())
					.filter(found -> principal.stillValid(found) && !isExpired(session));
			if (user.isPresent()) {
				var context = SecurityContextHolder.createEmptyContext();
				context.setAuthentication(AccountPrincipal.authentication(user.get()));
				SecurityContextHolder.setContext(context);
			} else {
				SecurityContextHolder.clearContext();
				if (session != null) {
					session.invalidate();
				}
			}
		}
		chain.doFilter(request, response);
	}

	// აქტიური სესიაც ვადის გასვლისას იხურება.
	private boolean isExpired(HttpSession session) {
		return session != null
				&& Instant.ofEpochMilli(session.getCreationTime()).plus(sessionMaxAge).isBefore(Instant.now());
	}
}
