package ge.seu.media.notification;

import ge.seu.media.history.HistoryAction;
import ge.seu.media.user.User;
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
@Table(name = "notification")
public class Notification {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id")
	private User user;

	@Enumerated(EnumType.STRING)
	private HistoryAction action;

	private String materialPublicId;

	private String materialTitle;

	private String comment;

	private Instant createdAt;

	private Instant readAt;

	protected Notification() {
	}

	Notification(User user, HistoryAction action, String materialPublicId, String materialTitle, String comment) {
		this.user = user;
		this.action = action;
		this.materialPublicId = materialPublicId;
		this.materialTitle = materialTitle;
		this.comment = comment;
		this.createdAt = Instant.now();
	}

	void markRead(Instant now) {
		if (readAt == null) {
			readAt = now;
		}
	}

	public Long getId() {
		return id;
	}

	public HistoryAction getAction() {
		return action;
	}

	public String getMaterialPublicId() {
		return materialPublicId;
	}

	public String getMaterialTitle() {
		return materialTitle;
	}

	public String getComment() {
		return comment;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getReadAt() {
		return readAt;
	}
}
