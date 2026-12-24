package ge.seu.media.notification;

import ge.seu.media.auth.CurrentActor;
import ge.seu.media.notification.dto.InboxResponse;
import ge.seu.media.notification.dto.NotificationPageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InboxController {

	private final InboxService service;
	private final CurrentActor actor;

	public InboxController(InboxService service, CurrentActor actor) {
		this.service = service;
		this.actor = actor;
	}

	@GetMapping("/panel/inbox")
	public InboxResponse counts() {
		return service.counts(actor.get());
	}

	@GetMapping("/panel/notifications")
	public NotificationPageResponse list(@PageableDefault(size = 20) Pageable pageable) {
		return service.list(pageable, actor.get());
	}

	@PostMapping("/panel/notifications/read")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void readAll() {
		service.readAll(actor.get());
	}
}
