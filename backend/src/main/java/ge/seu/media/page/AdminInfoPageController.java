package ge.seu.media.page;

import ge.seu.media.page.dto.AdminInfoPageResponse;
import ge.seu.media.page.dto.InfoPageRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// /admin/** მხოლოდ ADMIN როლისთვისაა (SecurityConfig).
@RestController
public class AdminInfoPageController {

	private final AdminInfoPageService service;

	public AdminInfoPageController(AdminInfoPageService service) {
		this.service = service;
	}

	@GetMapping("/admin/pages/{code}")
	public AdminInfoPageResponse one(@PathVariable String code) {
		return service.one(code);
	}

	@PutMapping("/admin/pages/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void update(@PathVariable String code, @Valid @RequestBody InfoPageRequest request) {
		service.update(code, request);
	}
}
