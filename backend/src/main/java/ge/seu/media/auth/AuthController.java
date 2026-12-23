package ge.seu.media.auth;

import ge.seu.media.auth.dto.LoginRequest;
import ge.seu.media.auth.dto.MeResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// გასვლას (/auth/logout) Spring Security თვითონ ამუშავებს.
@RestController
public class AuthController {

	private final AuthService service;

	public AuthController(AuthService service) {
		this.service = service;
	}

	// კლიენტი აქედან იღებს CSRF cookie-ს, სანამ რამეს შეცვლის.
	@GetMapping("/auth/csrf")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void csrf(CsrfToken token) {
		token.getToken();
	}

	@PostMapping("/auth/login")
	public MeResponse login(@Valid @RequestBody LoginRequest body, HttpServletRequest request,
			HttpServletResponse response) {
		return new MeResponse(service.login(body.username(), body.password(), request, response));
	}

	@GetMapping("/auth/me")
	public MeResponse me(Principal principal) {
		return new MeResponse(principal.getName());
	}
}
