package ge.seu.media.material;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.ListIndexBase;

// გამოქვეყნებული მასალის შესწორება. დამტკიცებამდე საიტზე არ ჩანს.
@Entity
@Table(name = "material_edit")
public class MaterialEdit extends MaterialContent {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "material_id")
	private Material material;

	// DRAFT, PENDING, RETURNED ან REJECTED.
	@Enumerated(EnumType.STRING)
	private MaterialStatus status;

	private Instant submittedAt;

	private String decisionComment;

	@ElementCollection
	@CollectionTable(name = "material_edit_photo", joinColumns = @JoinColumn(name = "edit_id"))
	@OrderColumn(name = "position")
	@ListIndexBase(1)
	@Column(name = "url")
	private List<String> photos = new ArrayList<>();

	@ElementCollection
	@CollectionTable(name = "material_edit_author", joinColumns = @JoinColumn(name = "edit_id"))
	@OrderColumn(name = "position")
	@ListIndexBase(1)
	private List<MaterialAuthor> authors = new ArrayList<>();

	protected MaterialEdit() {
	}

	MaterialEdit(Material material) {
		this.material = material;
		this.status = MaterialStatus.DRAFT;
	}

	// უარყოფილის შემდეგ შესწორება თავიდან იწყება.
	void reopen() {
		if (status == MaterialStatus.REJECTED) {
			status = MaterialStatus.DRAFT;
			decisionComment = null;
		}
	}

	void submit(Instant now) {
		status = MaterialStatus.PENDING;
		submittedAt = now;
	}

	void withdraw() {
		status = MaterialStatus.DRAFT;
	}

	void refuse(MaterialStatus decision, String comment) {
		status = decision;
		decisionComment = comment;
	}

	public Material getMaterial() {
		return material;
	}

	public MaterialStatus getStatus() {
		return status;
	}

	public Instant getSubmittedAt() {
		return submittedAt;
	}

	public String getDecisionComment() {
		return decisionComment;
	}

	@Override
	public Section getSection() {
		return material.getSection();
	}

	@Override
	public List<String> getPhotos() {
		return photos;
	}

	@Override
	public List<MaterialAuthor> getAuthors() {
		return authors;
	}
}
