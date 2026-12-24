package ge.seu.media.auth;

import ge.seu.media.error.NotFoundException;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

	private final UserRepository users;

	public AccountService(UserRepository users) {
		this.users = users;
	}

	public User current(AccountPrincipal principal) {
		if (principal == null) {
			throw new NotFoundException();
		}
		return users.findById(principal.userId()).orElseThrow(NotFoundException::new);
	}
}
