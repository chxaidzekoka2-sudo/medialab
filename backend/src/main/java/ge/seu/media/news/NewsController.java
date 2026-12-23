package ge.seu.media.news;

import ge.seu.media.material.Semester;
import ge.seu.media.news.dto.NewsDetailResponse;
import ge.seu.media.news.dto.NewsPageResponse;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NewsController {

	private final NewsService service;

	public NewsController(NewsService service) {
		this.service = service;
	}

	@GetMapping("/news")
	public NewsPageResponse list(@RequestParam(required = false) Integer year,
			@RequestParam(required = false) Semester semester, @PageableDefault(size = 12) Pageable pageable) {
		return service.published(year, semester, pageable);
	}

	@GetMapping("/news/{publicId}")
	public NewsDetailResponse one(@PathVariable String publicId) {
		return service.publishedOne(publicId);
	}

	@GetMapping("/news/years")
	public List<Integer> years() {
		return service.publishedYears();
	}
}
