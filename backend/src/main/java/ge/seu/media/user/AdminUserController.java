package ge.seu.media.user;

import ge.seu.media.auth.CurrentActor;
import ge.seu.media.user.dto.AddUserRequest;
import ge.seu.media.user.dto.UserPageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// /admin/** მხოლოდ ADMIN როლისთვისაა (SecurityConfig).
@RestController
@RequestMapping("/admin/users")
public class AdminUserController {

	private final AdminUserService service;
	private final CurrentActor actor;

	public AdminUserController(AdminUserService service, CurrentActor actor) {
		this.service = service;
		this.actor = actor;
	}

	@GetMapping
	public UserPageResponse list(@PageableDefault(size = 20) Pageable pageable) {
		return service.list(pageable);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public void add(@Valid @RequestBody AddUserRequest request) {
		service.add(request, actor.get());
	}

	@PostMapping("/{id}/revoke")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void revoke(@PathVariable long id) {
		service.revoke(id, actor.get());
	}

	@PostMapping("/{id}/restore")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void restore(@PathVariable long id) {
		service.restore(id, actor.get());
	}
}
