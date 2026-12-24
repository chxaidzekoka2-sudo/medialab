package ge.seu.media.auth;

import ge.seu.media.user.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

// უფლებები ყოველ მოთხოვნაზე ბაზიდან იკითხება: ჩამორთმეული როლი მაშინვე წყვეტს მოქმედებას.
public class CurrentAccountFilter extends OncePerRequestFilter {

	private final UserRepository users;

	public CurrentAccountFilter(UserRepository users) {
		this.users = users;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		var current = SecurityContextHolder.getContext().getAuthentication();
		if (current != null && current.getPrincipal() instanceof AccountPrincipal principal) {
			var user = users.findById(principal.userId()).filter(principal::stillValid);
			if (user.isPresent()) {
				var context = SecurityContextHolder.createEmptyContext();
				context.setAuthentication(AccountPrincipal.authentication(user.get()));
				SecurityContextHolder.setContext(context);
			} else {
				SecurityContextHolder.clearContext();
				var session = request.getSession(false);
				if (session != null) {
					session.invalidate();
				}
			}
		}
		chain.doFilter(request, response);
	}
}
