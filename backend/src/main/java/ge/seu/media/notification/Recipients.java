package ge.seu.media.notification;

import ge.seu.media.history.HistoryAction;
import ge.seu.media.history.HistoryRecorded;
import ge.seu.media.user.Role;
import ge.seu.media.user.RoleState;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

// ვის ეგზავნება შეტყობინება (BRD 8): ახალი მოთხოვნა – გადამწყვეტს, გადაწყვეტილება – ამტვირთველს.
@Component
class Recipients {

	private final UserRepository users;

	Recipients(UserRepository users) {
		this.users = users;
	}

	List<User> of(HistoryRecorded event) {
		var entry = event.entry();
		var actor = entry.getActor();
		var list = switch (entry.getAction()) {
			case SUBMITTED, EDIT_REQUESTED -> users.findByRoleInAndRoleState(List.of(Role.EDITOR, Role.ADMIN), RoleState.ACTIVE);
			case DEACTIVATION_REQUESTED, DELETION_REQUESTED, ROLE_REQUESTED -> users.findByRoleInAndRoleState(List.of(Role.ADMIN), RoleState.ACTIVE);
			case APPROVED, RETURNED, REJECTED, EDIT_APPROVED, EDIT_RETURNED, REQUEST_DECLINED, DEACTIVATED, DELETED,
					ROLE_APPROVED, ROLE_REJECTED -> event.owner() == null ? List.<User>of() : List.of(event.owner());
			default -> List.<User>of();
		};
		// საკუთარ მოქმედებაზე შეტყობინება არ მოდის; როლის მოთხოვნაზე მომთხოვნი თავად არის „მოქმედი“.
		return list.stream()
				.filter(Objects::nonNull)
				.filter(u -> entry.getAction() == HistoryAction.ROLE_REQUESTED || actor == null
						|| !actor.getId().equals(u.getId()))
				.toList();
	}
}
