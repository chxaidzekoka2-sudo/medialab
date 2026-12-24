package ge.seu.media.auth;

import ge.seu.media.auth.dto.ForgotRequest;
import ge.seu.media.auth.dto.LoginRequest;
import ge.seu.media.auth.dto.MeResponse;
import ge.seu.media.auth.dto.RegisterRequest;
import ge.seu.media.auth.dto.TokenPasswordRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// გასვლას (/auth/logout) Spring Security თვითონ ამუშავებს.
@RestController
public class AuthController {

	private final LoginService logins;
	private final RegistrationService registrations;
	private final PasswordResetService resets;
	private final AccountService accounts;

	public AuthController(LoginService logins, RegistrationService registrations, PasswordResetService resets,
			AccountService accounts) {
		this.logins = logins;
		this.registrations = registrations;
		this.resets = resets;
		this.accounts = accounts;
	}

	// კლიენტი აქედან იღებს CSRF cookie-ს, სანამ რამეს შეცვლის.
	@GetMapping("/auth/csrf")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void csrf(CsrfToken token) {
		token.getToken();
	}

	@PostMapping("/auth/register")
	@ResponseStatus(HttpStatus.ACCEPTED)
	public void register(@Valid @RequestBody RegisterRequest body, HttpServletRequest request) {
		registrations.register(body, request.getRemoteAddr());
	}

	@PostMapping("/auth/confirm")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void confirm(@Valid @RequestBody TokenPasswordRequest body, HttpServletRequest request) {
		registrations.confirm(body.token(), body.password(), request.getRemoteAddr());
	}

	@PostMapping("/auth/login")
	public MeResponse login(@Valid @RequestBody LoginRequest body, HttpServletRequest request,
			HttpServletResponse response) {
		return MeResponse.of(logins.login(body.email(), body.password(), request, response));
	}

	@PostMapping("/auth/forgot")
	@ResponseStatus(HttpStatus.ACCEPTED)
	public void forgot(@Valid @RequestBody ForgotRequest body, HttpServletRequest request) {
		resets.forgot(body.email(), request.getRemoteAddr());
	}

	@PostMapping("/auth/reset")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void reset(@Valid @RequestBody TokenPasswordRequest body) {
		resets.reset(body.token(), body.password());
	}

	@GetMapping("/auth/me")
	public MeResponse me(@AuthenticationPrincipal AccountPrincipal principal) {
		return MeResponse.of(accounts.current(principal));
	}
}
