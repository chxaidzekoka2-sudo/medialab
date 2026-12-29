package ge.seu.media.notification;

import ge.seu.media.auth.AccountPrincipal;
import ge.seu.media.notification.dto.NotificationPageResponse;
import ge.seu.media.notification.dto.SummaryResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// /notifications/** მხოლოდ დამტკიცებული როლის მქონესთვისაა (SecurityConfig); ყველა მხოლოდ საკუთარს ხედავს.
@RestController
@RequestMapping("/notifications")
public class NotificationController {

	private final NotificationService service;

	public NotificationController(NotificationService service) {
		this.service = service;
	}

	@GetMapping
	public NotificationPageResponse list(@AuthenticationPrincipal AccountPrincipal me,
			@PageableDefault(size = 20) Pageable pageable) {
		return service.list(me.userId(), pageable);
	}

	@GetMapping("/summary")
	public SummaryResponse summary(@AuthenticationPrincipal AccountPrincipal me) {
		return service.summary(me.userId());
	}

	@PostMapping("/{id}/read")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void read(@AuthenticationPrincipal AccountPrincipal me, @PathVariable long id) {
		service.read(me.userId(), id);
	}

	@PostMapping("/read-all")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void readAll(@AuthenticationPrincipal AccountPrincipal me) {
		service.readAll(me.userId());
	}
}
