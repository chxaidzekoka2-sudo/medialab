package ge.seu.media.user;

import ge.seu.media.auth.AccountPrincipal;
import ge.seu.media.user.dto.RoleAgainRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// უარყოფილი ან გაუქმებული მომხმარებელი როლს ხელახლა ითხოვს, მხოლოდ საკუთარ ანგარიშზე.
@RestController
public class MyRoleRequestController {

	private final RoleRequestService service;

	public MyRoleRequestController(RoleRequestService service) {
		this.service = service;
	}

	@PostMapping("/role-requests")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void requestAgain(@AuthenticationPrincipal AccountPrincipal me, @Valid @RequestBody RoleAgainRequest request) {
		service.requestAgain(me.userId(), request.role());
	}
}
