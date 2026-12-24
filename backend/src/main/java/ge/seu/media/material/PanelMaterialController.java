package ge.seu.media.material;

import ge.seu.media.auth.CurrentActor;
import ge.seu.media.material.dto.AdminMaterialPageResponse;
import ge.seu.media.material.dto.AdminMaterialResponse;
import ge.seu.media.material.dto.MaterialRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// /panel/** ნებისმიერი აქტიური როლისთვისაა (SecurityConfig); მფლობელობა service-ში მოწმდება.
@RestController
@RequestMapping("/panel/materials")
public class PanelMaterialController {

	private final PanelMaterialService service;
	private final CurrentActor actor;

	public PanelMaterialController(PanelMaterialService service, CurrentActor actor) {
		this.service = service;
		this.actor = actor;
	}

	@GetMapping
	public AdminMaterialPageResponse mine(@PageableDefault(size = 20) Pageable pageable) {
		return service.mine(pageable, actor.get());
	}

	@GetMapping("/{publicId}")
	public AdminMaterialResponse one(@PathVariable String publicId) {
		return service.one(publicId, actor.get());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public AdminMaterialResponse create(@Valid @RequestBody MaterialRequest request) {
		return service.create(request, actor.get());
	}

	@PutMapping("/{publicId}")
	public AdminMaterialResponse update(@PathVariable String publicId, @Valid @RequestBody MaterialRequest request) {
		return service.update(publicId, request, actor.get());
	}

	@PostMapping("/{publicId}/submit")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void submit(@PathVariable String publicId) {
		service.submit(publicId, actor.get());
	}

	@PostMapping("/{publicId}/request-deactivation")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void requestDeactivation(@PathVariable String publicId) {
		service.requestDeactivation(publicId, actor.get());
	}

	@PostMapping("/{publicId}/request-deletion")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void requestDeletion(@PathVariable String publicId) {
		service.requestDeletion(publicId, actor.get());
	}
}
