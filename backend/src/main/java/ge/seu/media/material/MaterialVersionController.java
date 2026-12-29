package ge.seu.media.material;

import ge.seu.media.material.dto.VersionPageResponse;
import ge.seu.media.material.dto.VersionResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// /admin/** მხოლოდ ADMIN როლისთვისაა (SecurityConfig).
@RestController
@RequestMapping("/admin/materials/{publicId}/versions")
public class MaterialVersionController {

	private final MaterialVersionService service;

	public MaterialVersionController(MaterialVersionService service) {
		this.service = service;
	}

	@GetMapping
	public VersionPageResponse list(@PathVariable String publicId, @PageableDefault(size = 20) Pageable pageable) {
		return service.list(publicId, pageable);
	}

	@GetMapping("/{number}")
	public VersionResponse one(@PathVariable String publicId, @PathVariable int number) {
		return service.one(publicId, number);
	}
}
