package ge.seu.media.material;

import ge.seu.media.auth.AccountPrincipal;
import ge.seu.media.material.dto.DecisionRequest;
import ge.seu.media.material.dto.ReviewPageResponse;
import ge.seu.media.material.dto.ReviewResponse;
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

// /review/** მხოლოდ რედაქტორისა და ადმინისთვისაა (SecurityConfig).
@RestController
@RequestMapping("/review/materials")
public class MaterialReviewController {

	private final MaterialReviewService service;

	public MaterialReviewController(MaterialReviewService service) {
		this.service = service;
	}

	@GetMapping
	public ReviewPageResponse list(@AuthenticationPrincipal AccountPrincipal me,
			@PageableDefault(size = 20) Pageable pageable) {
		return service.list(me.userId(), pageable);
	}

	@GetMapping("/{publicId}")
	public ReviewResponse one(@AuthenticationPrincipal AccountPrincipal me, @PathVariable String publicId) {
		return service.one(me.userId(), publicId);
	}

	@PostMapping("/{publicId}/approve")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void approve(@AuthenticationPrincipal AccountPrincipal me, @PathVariable String publicId) {
		service.approve(me.userId(), publicId);
	}

	@PostMapping("/{publicId}/return")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void returnToCreator(@AuthenticationPrincipal AccountPrincipal me, @PathVariable String publicId,
			@Valid @RequestBody DecisionRequest request) {
		service.returnToCreator(me.userId(), publicId, request.comment());
	}

	@PostMapping("/{publicId}/reject")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void reject(@AuthenticationPrincipal AccountPrincipal me, @PathVariable String publicId,
			@Valid @RequestBody DecisionRequest request) {
		service.reject(me.userId(), publicId, request.comment());
	}
}
