package ge.seu.media.user;

import ge.seu.media.auth.Actor;
import ge.seu.media.history.HistoryAction;
import ge.seu.media.history.HistoryService;
import ge.seu.media.error.ConflictException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.user.dto.RoleRequestPageResponse;
import ge.seu.media.user.dto.RoleRequestResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// რეგისტრაციის მოთხოვნები: მხოლოდ მეილდადასტურებული (REQUESTED) მომხმარებლები.
@Service
public class RoleRequestService {

	private final UserRepository users;
	private final HistoryService history;

	public RoleRequestService(UserRepository users, HistoryService history) {
		this.users = users;
		this.history = history;
	}

	// ძველი მოთხოვნა პირველია.
	@Transactional(readOnly = true)
	public RoleRequestPageResponse list(Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id"));
		var page = users.findByRoleState(RoleState.REQUESTED, request);
		var rows = page.map(u -> new RoleRequestResponse(u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(),
				u.getRole()));
		return new RoleRequestPageResponse(rows.getContent(), page.getNumber(), page.getTotalPages());
	}

	@Transactional
	public void approve(long id, Actor actor) {
		decide(id, RoleState.ACTIVE, actor, HistoryAction.ROLE_APPROVED);
	}

	@Transactional
	public void reject(long id, Actor actor) {
		decide(id, RoleState.REJECTED, actor, HistoryAction.ROLE_REJECTED);
	}

	private void decide(long id, RoleState decision, Actor actor, HistoryAction action) {
		var user = users.findForUpdate(id).orElseThrow(NotFoundException::new);
		if (user.getRoleState() != RoleState.REQUESTED) {
			throw new ConflictException();
		}
		user.changeState(decision);
		history.user(actor, action, user);
	}
}
