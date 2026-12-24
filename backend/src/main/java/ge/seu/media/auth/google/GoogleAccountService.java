package ge.seu.media.auth.google;

import ge.seu.media.auth.google.dto.GoogleCompleteRequest;
import ge.seu.media.history.HistoryAction;
import ge.seu.media.history.HistoryService;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GoogleAccountService {

	private final UserRepository users;
	private final HistoryService history;

	public GoogleAccountService(UserRepository users, HistoryService history) {
		this.users = users;
		this.history = history;
	}

	// ცნობილი ანგარიში ბრუნდება (მეილით ნაპოვნს Google ებმის). ცარიელი: ჯერ როლი და წესები უნდა აირჩიოს.
	// დაუდასტურებელ ანგარიშს არ ვენდობით: ის შეიძლება სხვამ შეავსო ამ მეილზე.
	public Optional<User> signIn(GoogleProfile profile) {
		var bySubject = users.findByGoogleSubject(profile.subject());
		if (bySubject.isPresent()) {
			return bySubject;
		}
		return users.findByEmail(profile.email())
				.filter(user -> user.getRoleState() != RoleState.UNCONFIRMED && user.getGoogleSubject() == null)
				.map(user -> {
					user.linkGoogle(profile.subject());
					return user;
				});
	}

	// Google-ით რეგისტრაცია პირდაპირ ადმინის რიგში დგება (TD-18.3). ძველი დაუდასტურებელი მონაცემი და პაროლი იშლება.
	public User complete(GoogleProfile profile, GoogleCompleteRequest request) {
		var known = signIn(profile);
		if (known.isPresent()) {
			return known.get();
		}
		var user = users.findByEmail(profile.email()).orElseGet(() -> new User(profile.email(), RoleState.UNCONFIRMED));
		user.describe(request.firstName().strip(), request.lastName().strip(), request.role());
		user.changePassword(null);
		user.linkGoogle(profile.subject());
		user.acceptRules();
		user.confirmEmail();
		users.save(user);
		history.user(null, HistoryAction.ROLE_REQUESTED, user);
		return user;
	}
}
