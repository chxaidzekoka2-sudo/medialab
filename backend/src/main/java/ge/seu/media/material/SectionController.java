package ge.seu.media.material;

import ge.seu.media.material.dto.SectionsRequest;
import ge.seu.media.material.dto.SiteSectionResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SectionController {

	private final SectionService service;

	public SectionController(SectionService service) {
		this.service = service;
	}

	// საჯარო: განყოფილება სულ ხუთია, ამიტომ გვერდებად არ იყოფა.
	@GetMapping("/sections")
	public List<SiteSectionResponse> list() {
		return service.list();
	}

	// /admin/** მხოლოდ ADMIN როლისთვისაა (SecurityConfig).
	@PutMapping("/admin/sections")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void update(@Valid @RequestBody SectionsRequest request) {
		service.update(request);
	}
}
