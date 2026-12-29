package ge.seu.media.material;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;

// დამმატებლის მოთხოვნა, რომ მასალა საიტიდან მოიხსნას ან წაიშალოს.
@Entity
@Table(name = "material_removal")
public class MaterialRemoval {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "material_id")
	private Material material;

	@Enumerated(EnumType.STRING)
	private RemovalKind kind;

	private Instant requestedAt;

	// null: მოთხოვნა ელოდება. ივსება, როცა ადმინი აბრუნებს.
	private String decisionComment;

	protected MaterialRemoval() {
	}

	MaterialRemoval(Material material) {
		this.material = material;
	}

	void request(RemovalKind newKind, Instant now) {
		kind = newKind;
		requestedAt = now;
		decisionComment = null;
	}

	void returnWith(String comment) {
		decisionComment = comment;
	}

	public boolean isPending() {
		return decisionComment == null;
	}

	public Material getMaterial() {
		return material;
	}

	public RemovalKind getKind() {
		return kind;
	}

	public Instant getRequestedAt() {
		return requestedAt;
	}

	public String getDecisionComment() {
		return decisionComment;
	}
}
