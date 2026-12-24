package ge.seu.media.profile;

import ge.seu.media.error.NotFoundException;
import ge.seu.media.profile.dto.ProfileResponse;
import ge.seu.media.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

	private final UserRepository users;

	public ProfileService(UserRepository users) {
		this.users = users;
	}

	// სახელი მხოლოდ ელფოსტის დადასტურების შემდეგ არსებობს; მანამდე პროფილი არ ჩანს.
	@Transactional(readOnly = true)
	public ProfileResponse one(String code) {
		return users.findByProfileCode(code)
				.filter(u -> u.getFirstName() != null)
				.map(u -> new ProfileResponse(u.getProfileCode(), u.getFirstName(), u.getLastName()))
				.orElseThrow(NotFoundException::new);
	}
}
