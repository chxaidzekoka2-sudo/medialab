package ge.seu.media.material;

import ge.seu.media.material.dto.MaterialDetailResponse;
import ge.seu.media.material.dto.MaterialPageResponse;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MaterialController {

	private final MaterialService service;

	public MaterialController(MaterialService service) {
		this.service = service;
	}

	@GetMapping("/materials")
	public MaterialPageResponse list(
			@RequestParam(required = false) SectionCode section,
			@RequestParam(required = false) Integer year,
			@RequestParam(required = false) Semester semester,
			@RequestParam(required = false) String author,
			@RequestParam(defaultValue = "false") boolean home,
			@RequestParam(required = false) String profile,
			@PageableDefault(size = 12) Pageable pageable) {
		return service.published(section, year, semester, author, home, profile, pageable);
	}

	@GetMapping("/materials/{publicId}")
	public MaterialDetailResponse one(@PathVariable String publicId) {
		return service.publishedOne(publicId);
	}

	// ფილტრისთვის: სასწავლო წლები, რომლებშიც გამოქვეყნებული მასალაა.
	@GetMapping("/materials/years")
	public List<Integer> years(@RequestParam(required = false) SectionCode section) {
		return service.publishedYears(section);
	}
}
