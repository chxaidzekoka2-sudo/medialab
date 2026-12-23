package ge.seu.media.page;

import ge.seu.media.page.dto.InfoPageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InfoPageController {

	private final InfoPageService service;

	public InfoPageController(InfoPageService service) {
		this.service = service;
	}

	@GetMapping("/pages/{code}")
	public InfoPageResponse one(@PathVariable String code, @RequestParam(defaultValue = "ge") String locale) {
		return service.one(code, locale);
	}
}
