package ge.seu.media.notification;

import ge.seu.media.material.Material;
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
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "notification")
public class Notification {

	// რამდენ ხანში მეორდება ვერგაგზავნილი წერილი (TD-8.24).
	private static final List<Duration> RETRIES = List.of(Duration.ofMinutes(1), Duration.ofMinutes(5),
			Duration.ofMinutes(15), Duration.ofMinutes(60), Duration.ofMinutes(240));

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	@Enumerated(EnumType.STRING)
	private NotificationKind kind;

	@Column(name = "material_public_id")
	private String materialPublicId;

	@Column(name = "material_title")
	private String materialTitle;

	// ვინ გამოგზავნა მასალა ან ვინ ითხოვს როლს.
	@Column(name = "person_name")
	private String personName;

	@Column(name = "created_at")
	private Instant createdAt;

	@Column(name = "read_at")
	private Instant readAt;

	@Enumerated(EnumType.STRING)
	@Column(name = "email_status")
	private EmailStatus emailStatus;

	@Column(name = "email_attempts")
	private int emailAttempts;

	@Column(name = "email_next_at")
	private Instant emailNextAt;

	protected Notification() {
	}

	private Notification(User user, NotificationKind kind, String personName) {
		this.user = user;
		this.kind = kind;
		this.personName = personName;
		this.createdAt = Instant.now();
		this.emailStatus = EmailStatus.PENDING;
		this.emailNextAt = createdAt;
	}

	static Notification aboutMaterial(User recipient, NotificationKind kind, Material material) {
		var created = new Notification(recipient, kind, material.getCreatorName());
		created.materialPublicId = material.getPublicId();
		created.materialTitle = material.getTitle();
		return created;
	}

	static Notification aboutRole(User recipient, NotificationKind kind, User person) {
		return new Notification(recipient, kind, person.getFirstName() + " " + person.getLastName());
	}

	void emailSent() {
		emailStatus = EmailStatus.SENT;
	}

	void emailSkipped() {
		emailStatus = EmailStatus.SKIPPED;
	}

	void emailFailed(Instant now) {
		if (emailAttempts == RETRIES.size()) {
			emailStatus = EmailStatus.FAILED;
		} else {
			emailNextAt = now.plus(RETRIES.get(emailAttempts));
		}
		emailAttempts++;
	}

	public Long getId() {
		return id;
	}

	public User getUser() {
		return user;
	}

	public NotificationKind getKind() {
		return kind;
	}

	public String getMaterialPublicId() {
		return materialPublicId;
	}

	public String getMaterialTitle() {
		return materialTitle;
	}

	public String getPersonName() {
		return personName;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getReadAt() {
		return readAt;
	}

	public EmailStatus getEmailStatus() {
		return emailStatus;
	}

	public Instant getEmailNextAt() {
		return emailNextAt;
	}
}
