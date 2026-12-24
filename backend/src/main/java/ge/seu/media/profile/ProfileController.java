package ge.seu.media.profile;

import ge.seu.media.profile.dto.ProfileResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

// საჯარო: ბმული ანგარიშის გარეშე იხსნება. ნამუშევრები: GET /materials?profile={code}.
@RestController
public class ProfileController {

	private final ProfileService service;

	public ProfileController(ProfileService service) {
		this.service = service;
	}

	@GetMapping("/profiles/{code}")
	public ProfileResponse one(@PathVariable String code) {
		return service.one(code);
	}
}
