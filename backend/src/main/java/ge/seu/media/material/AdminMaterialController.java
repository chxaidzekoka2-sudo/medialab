package ge.seu.media.material;

import ge.seu.media.auth.CurrentActor;
import ge.seu.media.material.dto.AdminMaterialPageResponse;
import ge.seu.media.material.dto.AdminMaterialResponse;
import ge.seu.media.material.dto.DecisionRequest;
import ge.seu.media.material.dto.MaterialRequest;
import ge.seu.media.material.dto.QueuePageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// /admin/** მხოლოდ ADMIN როლისთვისაა (SecurityConfig).
@RestController
public class AdminMaterialController {

	private final AdminMaterialService service;
	private final CurrentActor actor;

	public AdminMaterialController(AdminMaterialService service, CurrentActor actor) {
		this.service = service;
		this.actor = actor;
	}

	@GetMapping("/admin/materials")
	public AdminMaterialPageResponse list(@PageableDefault(size = 20) Pageable pageable) {
		return service.list(pageable);
	}

	@GetMapping("/admin/materials/{publicId}")
	public AdminMaterialResponse one(@PathVariable String publicId) {
		return service.one(publicId, actor.get());
	}

	@PostMapping("/admin/materials")
	@ResponseStatus(HttpStatus.CREATED)
	public AdminMaterialResponse create(@Valid @RequestBody MaterialRequest request) {
		return service.create(request, actor.get());
	}

	@PutMapping("/admin/materials/{publicId}")
	public AdminMaterialResponse update(@PathVariable String publicId, @Valid @RequestBody MaterialRequest request) {
		return service.update(publicId, request, actor.get());
	}

	@PostMapping("/admin/materials/{publicId}/publish")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void publish(@PathVariable String publicId) {
		service.publish(publicId, actor.get());
	}

	@PostMapping("/admin/materials/{publicId}/deactivate")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deactivate(@PathVariable String publicId) {
		service.deactivate(publicId, actor.get());
	}

	@DeleteMapping("/admin/materials/{publicId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable String publicId) {
		service.delete(publicId, actor.get());
	}

	// ამტვირთველების დეაქტივაციისა და წაშლის მოთხოვნები.
	@GetMapping("/admin/material-requests")
	public QueuePageResponse requests(@PageableDefault(size = 20) Pageable pageable) {
		return service.removalRequests(pageable);
	}

	@PostMapping("/admin/material-requests/{publicId}/approve")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void approveRequest(@PathVariable String publicId) {
		service.approveRequest(publicId, actor.get());
	}

	@PostMapping("/admin/material-requests/{publicId}/decline")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void declineRequest(@PathVariable String publicId, @Valid @RequestBody DecisionRequest body) {
		service.declineRequest(publicId, body.comment(), actor.get());
	}
}
