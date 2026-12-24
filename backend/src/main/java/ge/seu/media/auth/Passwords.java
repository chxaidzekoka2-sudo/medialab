package ge.seu.media.auth;

import ge.seu.media.error.InvalidInputException;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// ახალი პაროლი: მინიმუმ 8 სიმბოლო; BCrypt მაქსიმუმ 72 ბაიტს იღებს (ქართული ასო 3 ბაიტია).
@Component
public class Passwords {

	private final PasswordEncoder encoder;

	public Passwords(PasswordEncoder encoder) {
		this.encoder = encoder;
	}

	public String hash(String password) {
		if (password.length() < 8 || tooLong(password)) {
			throw new InvalidInputException();
		}
		return encoder.encode(password);
	}

	public boolean matches(String password, String hash) {
		return hash != null && !tooLong(password) && encoder.matches(password, hash);
	}

	private static boolean tooLong(String password) {
		return password.getBytes(StandardCharsets.UTF_8).length > 72;
	}
}
