package ge.seu.media.audit;

import ge.seu.media.user.Role;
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

@Entity
@Table(name = "audit_log")
public class AuditEntry {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// null: მოქმედება სისტემამ შეასრულა.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "actor_id")
	private User actor;

	@Enumerated(EnumType.STRING)
	private AuditAction action;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	// როლი იმ მომენტში: მოგვიანებით შეიძლება შეიცვალოს.
	@Enumerated(EnumType.STRING)
	private Role role;

	@Column(name = "created_at")
	private Instant createdAt;

	protected AuditEntry() {
	}

	AuditEntry(User actor, AuditAction action, User user) {
		this.actor = actor;
		this.action = action;
		this.user = user;
		this.role = user.getRole();
		this.createdAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public User getActor() {
		return actor;
	}

	public AuditAction getAction() {
		return action;
	}

	public User getUser() {
		return user;
	}

	public Role getRole() {
		return role;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
