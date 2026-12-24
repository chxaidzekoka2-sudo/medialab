package ge.seu.media.auth;

import ge.seu.media.error.InvalidTokenException;
import ge.seu.media.user.User;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// ერთჯერადი ნიშნები მეილის ბმულებისთვის, 24 საათით.
@Service
@Transactional
public class TokenService {

	private static final Duration LIFETIME = Duration.ofHours(24);

	private final SecureRandom random = new SecureRandom();
	private final EmailTokenRepository tokens;

	public TokenService(EmailTokenRepository tokens) {
		this.tokens = tokens;
	}

	public String issue(User user, TokenKind kind) {
		var bytes = new byte[32];
		random.nextBytes(bytes);
		var token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		tokens.deleteFor(user, kind);
		tokens.save(new EmailToken(user, kind, hash(token), Instant.now().plus(LIFETIME)));
		return token;
	}

	// ნიშანი ჯერ არ იხარჯება: გამომძახებელი ამოწმებს დანარჩენს და მერე იძახებს use().
	public EmailToken require(String token, TokenKind kind) {
		return tokens.findByTokenHash(hash(token))
				.filter(found -> found.usable(kind))
				.orElseThrow(InvalidTokenException::new);
	}

	private static String hash(String token) {
		try {
			var digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
