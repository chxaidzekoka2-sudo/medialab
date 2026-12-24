package ge.seu.media.material;

import ge.seu.media.material.dto.SectionInfoResponse;
import ge.seu.media.material.dto.SectionRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// GET /sections საჯაროა (მენიუ); /admin/** მხოლოდ ADMIN-ისთვის (TD-8.17).
@RestController
public class SectionController {

	private final SectionService service;

	public SectionController(SectionService service) {
		this.service = service;
	}

	@GetMapping("/sections")
	public List<SectionInfoResponse> list() {
		return service.list();
	}

	@PutMapping("/admin/sections/{code}")
	public SectionInfoResponse edit(@PathVariable SectionCode code, @Valid @RequestBody SectionRequest request) {
		return service.edit(code, request);
	}
}
