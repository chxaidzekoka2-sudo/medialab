package ge.seu.media.material;

import ge.seu.media.auth.AccountPrincipal;
import ge.seu.media.material.dto.AdminMaterialPageResponse;
import ge.seu.media.material.dto.AdminMaterialResponse;
import ge.seu.media.material.dto.MaterialRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// /admin/** მხოლოდ ADMIN როლისთვისაა (SecurityConfig).
@RestController
@RequestMapping("/admin/materials")
public class AdminMaterialController {

	private final AdminMaterialService service;

	public AdminMaterialController(AdminMaterialService service) {
		this.service = service;
	}

	@GetMapping
	public AdminMaterialPageResponse list(@PageableDefault(size = 20) Pageable pageable) {
		return service.list(pageable);
	}

	@GetMapping("/{publicId}")
	public AdminMaterialResponse one(@PathVariable String publicId) {
		return service.one(publicId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public AdminMaterialResponse create(@Valid @RequestBody MaterialRequest request,
			@AuthenticationPrincipal AccountPrincipal admin) {
		return service.create(request, admin.userId());
	}

	@PutMapping("/{publicId}")
	public AdminMaterialResponse update(@PathVariable String publicId, @Valid @RequestBody MaterialRequest request,
			@AuthenticationPrincipal AccountPrincipal admin) {
		return service.update(publicId, request, admin.userId());
	}

	@PostMapping("/{publicId}/publish")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void publish(@PathVariable String publicId, @AuthenticationPrincipal AccountPrincipal admin) {
		service.publish(publicId, admin.userId());
	}

	@PostMapping("/{publicId}/deactivate")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deactivate(@PathVariable String publicId, @AuthenticationPrincipal AccountPrincipal admin) {
		service.deactivate(publicId, admin.userId());
	}

	// confirm=true-ს გარეშე არაფერი იშლება.
	@DeleteMapping("/{publicId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable String publicId, @RequestParam(defaultValue = "false") boolean confirm,
			@AuthenticationPrincipal AccountPrincipal admin) {
		service.delete(publicId, confirm, admin.userId());
	}
}
