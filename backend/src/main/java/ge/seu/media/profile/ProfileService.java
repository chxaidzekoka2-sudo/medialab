package ge.seu.media.profile;

import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.MaterialService;
import ge.seu.media.profile.dto.ProfileResponse;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

	private final UserRepository users;
	private final MaterialService materials;

	public ProfileService(UserRepository users, MaterialService materials) {
		this.users = users;
		this.materials = materials;
	}

	// ბმული მუდმივია: როლის გაუქმების შემდეგაც იხსნება, თუ გამოქვეყნებული ნამუშევარი არის.
	@Transactional(readOnly = true)
	public ProfileResponse one(String code) {
		return users.findByProfileCode(code)
				.filter(user -> user.getRoleState() == RoleState.ACTIVE || materials.hasPublished(code))
				.map(user -> new ProfileResponse(user.getFirstName(), user.getLastName()))
				.orElseThrow(NotFoundException::new);
	}
}
