package ge.seu.media.user;

import ge.seu.media.auth.CurrentActor;
import ge.seu.media.user.dto.RoleRequestPageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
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
	private final CurrentActor actor;

	public RoleRequestController(RoleRequestService service, CurrentActor actor) {
		this.service = service;
		this.actor = actor;
	}

	@GetMapping
	public RoleRequestPageResponse list(@PageableDefault(size = 20) Pageable pageable) {
		return service.list(pageable);
	}

	@PostMapping("/{id}/approve")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void approve(@PathVariable long id) {
		service.approve(id, actor.get());
	}

	@PostMapping("/{id}/reject")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void reject(@PathVariable long id) {
		service.reject(id, actor.get());
	}
}
