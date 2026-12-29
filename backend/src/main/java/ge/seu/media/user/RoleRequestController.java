package ge.seu.media.user;

import ge.seu.media.auth.AccountPrincipal;
import ge.seu.media.user.dto.RoleRequestPageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// /admin/** მხოლოდ ADMIN როლისთვისაა (SecurityConfig).
@RestController
@RequestMapping("/admin/role-requests")
public class RoleRequestController {

	private final RoleRequestService service;

	public RoleRequestController(RoleRequestService service) {
		this.service = service;
	}

	@GetMapping
	public RoleRequestPageResponse list(@PageableDefault(size = 20) Pageable pageable) {
		return service.list(pageable);
	}

	@PostMapping("/{id}/approve")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void approve(@PathVariable long id, @AuthenticationPrincipal AccountPrincipal admin) {
		service.approve(id, admin.userId());
	}

	@PostMapping("/{id}/reject")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void reject(@PathVariable long id, @AuthenticationPrincipal AccountPrincipal admin) {
		service.reject(id, admin.userId());
	}
}
