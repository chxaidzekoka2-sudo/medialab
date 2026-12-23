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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.ListIndexBase;

@Entity
@Table(name = "material")
public class Material {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String publicId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "section_code")
	private Section section;

	private String title;

	private String description;

	private Integer academicYear;

	@Enumerated(EnumType.STRING)
	private Semester semester;

	@Enumerated(EnumType.STRING)
	private MaterialStatus status;

	private Instant publishedAt;

	private String coverUrl;

	private Integer durationSeconds;

	private Integer photoCount;

	private String audioUrl;

	private String transcript;

	private String videoUrl;

	private String pdfUrl;

	@ElementCollection
	@CollectionTable(name = "material_photo", joinColumns = @JoinColumn(name = "material_id"))
	@OrderColumn(name = "position")
	@ListIndexBase(1)
	@Column(name = "url")
	private List<String> photos = new ArrayList<>();

	@ElementCollection
	@CollectionTable(name = "material_author", joinColumns = @JoinColumn(name = "material_id"))
	@OrderColumn(name = "position")
	@ListIndexBase(1)
	@BatchSize(size = 50)
	private List<MaterialAuthor> authors = new ArrayList<>();

	public String getPublicId() {
		return publicId;
	}

	public Section getSection() {
		return section;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public Integer getAcademicYear() {
		return academicYear;
	}

	public Semester getSemester() {
		return semester;
	}

	public Instant getPublishedAt() {
		return publishedAt;
	}

	public String getCoverUrl() {
		return coverUrl;
	}

	public Integer getDurationSeconds() {
		return durationSeconds;
	}

	public Integer getPhotoCount() {
		return photoCount;
	}

	public String getAudioUrl() {
		return audioUrl;
	}

	public String getTranscript() {
		return transcript;
	}

	public String getVideoUrl() {
		return videoUrl;
	}

	public String getPdfUrl() {
		return pdfUrl;
	}

	public List<String> getPhotos() {
		return photos;
	}

	public List<MaterialAuthor> getAuthors() {
		return authors;
	}
}
