package ge.seu.media.material;

import ge.seu.media.user.User;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.ListIndexBase;

// გამოქვეყნებული მასალის წინა ვერსია. შენახვის შემდეგ აღარ იცვლება.
@Entity
@Table(name = "material_version")
public class MaterialVersion extends MaterialContent {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "material_id")
	private Material material;

	private Integer number;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "replaced_by")
	private User replacedBy;

	private Instant replacedAt;

	@ElementCollection
	@CollectionTable(name = "material_version_photo", joinColumns = @JoinColumn(name = "version_id"))
	@OrderColumn(name = "position")
	@ListIndexBase(1)
	@Column(name = "url")
	private List<String> photos = new ArrayList<>();

	@ElementCollection
	@CollectionTable(name = "material_version_author", joinColumns = @JoinColumn(name = "version_id"))
	@OrderColumn(name = "position")
	@ListIndexBase(1)
	private List<MaterialAuthor> authors = new ArrayList<>();

	protected MaterialVersion() {
	}

	// მასალის ახლანდელი შინაარსის ასლი.
	MaterialVersion(Material material) {
		this.material = material;
		copyFrom(material);
	}

	void replaced(int newNumber, User by, Instant now) {
		number = newNumber;
		replacedBy = by;
		replacedAt = now;
	}

	public Material getMaterial() {
		return material;
	}

	public Integer getNumber() {
		return number;
	}

	public String getReplacedByName() {
		return replacedBy.getFirstName() + " " + replacedBy.getLastName();
	}

	public Instant getReplacedAt() {
		return replacedAt;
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
