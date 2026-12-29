package ge.seu.media.news;

import ge.seu.media.auth.AccountPrincipal;
import ge.seu.media.news.dto.AdminNewsPageResponse;
import ge.seu.media.news.dto.AdminNewsResponse;
import ge.seu.media.news.dto.NewsRequest;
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
@RequestMapping("/admin/news")
public class AdminNewsController {

	private final AdminNewsService service;

	public AdminNewsController(AdminNewsService service) {
		this.service = service;
	}

	@GetMapping
	public AdminNewsPageResponse list(@PageableDefault(size = 20) Pageable pageable) {
		return service.list(pageable);
	}

	@GetMapping("/{publicId}")
	public AdminNewsResponse one(@PathVariable String publicId) {
		return service.one(publicId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public AdminNewsResponse create(@Valid @RequestBody NewsRequest request) {
		return service.create(request);
	}

	@PutMapping("/{publicId}")
	public AdminNewsResponse update(@PathVariable String publicId, @Valid @RequestBody NewsRequest request) {
		return service.update(publicId, request);
	}

	@PostMapping("/{publicId}/publish")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void publish(@PathVariable String publicId) {
		service.publish(publicId);
	}

	@PostMapping("/{publicId}/deactivate")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deactivate(@PathVariable String publicId) {
		service.deactivate(publicId);
	}

	// confirm=true-ს გარეშე არაფერი იშლება.
	@DeleteMapping("/{publicId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable String publicId, @RequestParam(defaultValue = "false") boolean confirm,
			@AuthenticationPrincipal AccountPrincipal admin) {
		service.delete(publicId, confirm, admin.userId());
	}
}
