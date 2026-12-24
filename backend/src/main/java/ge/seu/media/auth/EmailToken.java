package ge.seu.media.auth;

import ge.seu.media.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

// ბაზაში მხოლოდ ნიშნის ჰეში ინახება.
@Entity
@Table(name = "email_token")
public class EmailToken {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	@Enumerated(EnumType.STRING)
	private TokenKind kind;

	@Column(name = "token_hash")
	private String tokenHash;

	@Column(name = "expires_at")
	private Instant expiresAt;

	@Column(name = "used_at")
	private Instant usedAt;

	protected EmailToken() {
	}

	EmailToken(User user, TokenKind kind, String tokenHash, Instant expiresAt) {
		this.user = user;
		this.kind = kind;
		this.tokenHash = tokenHash;
		this.expiresAt = expiresAt;
	}

	boolean usable(TokenKind expected) {
		return kind == expected && usedAt == null && expiresAt.isAfter(Instant.now());
	}

	void use() {
		usedAt = Instant.now();
	}

	User getUser() {
		return user;
	}
}
