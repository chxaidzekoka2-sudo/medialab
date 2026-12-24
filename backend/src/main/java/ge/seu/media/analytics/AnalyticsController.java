package ge.seu.media.analytics;

import ge.seu.media.analytics.dto.AnalyticsPageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// /admin/** მხოლოდ ADMIN როლისთვისაა (SecurityConfig).
@RestController
public class AnalyticsController {

	private final AnalyticsService service;

	public AnalyticsController(AnalyticsService service) {
		this.service = service;
	}

	@GetMapping("/admin/analytics")
	public AnalyticsPageResponse perUploader(@PageableDefault(size = 50) Pageable pageable) {
		return service.perUploader(pageable);
	}
}
