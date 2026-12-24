package ge.seu.media.history;

import ge.seu.media.history.dto.HistoryPageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// /admin/** მხოლოდ ADMIN როლისთვისაა (SecurityConfig).
@RestController
public class HistoryController {

	private final HistoryService service;

	public HistoryController(HistoryService service) {
		this.service = service;
	}

	@GetMapping("/admin/history")
	public HistoryPageResponse list(@PageableDefault(size = 50) Pageable pageable) {
		return service.list(pageable);
	}
}
