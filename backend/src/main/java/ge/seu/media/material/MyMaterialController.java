package ge.seu.media.material;

import ge.seu.media.auth.AccountPrincipal;
import ge.seu.media.material.dto.AdminMaterialPageResponse;
import ge.seu.media.material.dto.AdminMaterialResponse;
import ge.seu.media.material.dto.MaterialRequest;
import ge.seu.media.material.dto.RemovalRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// /my/** მხოლოდ დამტკიცებული როლის მქონესთვისაა (SecurityConfig).
@RestController
@RequestMapping("/my/materials")
public class MyMaterialController {

	private final MyMaterialService service;

	public MyMaterialController(MyMaterialService service) {
		this.service = service;
	}

	@GetMapping
	public AdminMaterialPageResponse list(@AuthenticationPrincipal AccountPrincipal me,
			@PageableDefault(size = 20) Pageable pageable) {
		return service.list(me.userId(), pageable);
	}

	@GetMapping("/{publicId}")
	public AdminMaterialResponse one(@AuthenticationPrincipal AccountPrincipal me, @PathVariable String publicId) {
		return service.one(me.userId(), publicId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public AdminMaterialResponse create(@AuthenticationPrincipal AccountPrincipal me,
			@Valid @RequestBody MaterialRequest request) {
		return service.create(me.userId(), request);
	}

	@PutMapping("/{publicId}")
	public AdminMaterialResponse update(@AuthenticationPrincipal AccountPrincipal me, @PathVariable String publicId,
			@Valid @RequestBody MaterialRequest request) {
		return service.update(me.userId(), publicId, request);
	}

	@PostMapping("/{publicId}/submit")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void submit(@AuthenticationPrincipal AccountPrincipal me, @PathVariable String publicId) {
		service.submit(me.userId(), publicId);
	}

	@PostMapping("/{publicId}/removal")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void requestRemoval(@AuthenticationPrincipal AccountPrincipal me, @PathVariable String publicId,
			@Valid @RequestBody RemovalRequest request) {
		service.requestRemoval(me.userId(), publicId, request.kind());
	}
}
