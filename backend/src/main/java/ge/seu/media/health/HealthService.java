package ge.seu.media.health;

import org.springframework.stereotype.Service;

@Service
public class HealthService {

	private final HealthRepository repository;

	public HealthService(HealthRepository repository) {
		this.repository = repository;
	}

	public HealthResponse check() {
		repository.ping();
		return new HealthResponse("ok", "ok");
	}
}
