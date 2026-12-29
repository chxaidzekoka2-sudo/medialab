package ge.seu.media.user;

import ge.seu.media.auth.AccountPrincipal;
import ge.seu.media.user.dto.AddUserRequest;
import ge.seu.media.user.dto.UserPageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

	public AdminUserController(AdminUserService service) {
		this.service = service;
	}

	@GetMapping
	public UserPageResponse list(@PageableDefault(size = 20) Pageable pageable) {
		return service.list(pageable);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public void add(@Valid @RequestBody AddUserRequest request, @AuthenticationPrincipal AccountPrincipal admin) {
		service.add(request, admin.userId());
	}

	@PostMapping("/{id}/revoke")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void revoke(@PathVariable long id, @AuthenticationPrincipal AccountPrincipal admin) {
		service.revoke(id, admin.userId());
	}

	@PostMapping("/{id}/restore")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void restore(@PathVariable long id, @AuthenticationPrincipal AccountPrincipal admin) {
		service.restore(id, admin.userId());
	}
}
