package ge.seu.media.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

	private final HealthService service;

	public HealthController(HealthService service) {
		this.service = service;
	}

	@GetMapping("/health")
	public HealthResponse health() {
		return service.check();
	}
}
