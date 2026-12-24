package ge.seu.media.history;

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
@Table(name = "history")
public class HistoryEntry {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Instant at;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "actor_id")
	private User actor;

	private String actorName;

	@Enumerated(EnumType.STRING)
	private HistoryAction action;

	private String materialPublicId;

	private String materialTitle;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "target_user_id")
	private User targetUser;

	private String targetName;

	private String comment;

	protected HistoryEntry() {
	}

	HistoryEntry(User actor, String actorName, HistoryAction action, String materialPublicId, String materialTitle,
			User targetUser, String comment) {
		this.at = Instant.now();
		this.actor = actor;
		this.actorName = actorName;
		this.action = action;
		this.materialPublicId = materialPublicId;
		this.materialTitle = materialTitle;
		this.targetUser = targetUser;
		this.targetName = targetUser == null ? null : targetUser.getFirstName() + " " + targetUser.getLastName();
		this.comment = comment;
	}

	public Long getId() {
		return id;
	}

	public Instant getAt() {
		return at;
	}

	public User getActor() {
		return actor;
	}

	public String getActorName() {
		return actorName;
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

	public User getTargetUser() {
		return targetUser;
	}

	public String getTargetName() {
		return targetName;
	}

	public String getComment() {
		return comment;
	}
}
