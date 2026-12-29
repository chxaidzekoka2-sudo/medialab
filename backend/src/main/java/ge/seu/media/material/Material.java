package ge.seu.media.material;

import ge.seu.media.user.User;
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

	// null: მასალა ამ ველის გაჩენამდე დაემატა.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "created_by")
	private User createdBy;

	private String title;

	private String description;

	private Integer academicYear;

	@Enumerated(EnumType.STRING)
	private Semester semester;

	@Enumerated(EnumType.STRING)
	private MaterialStatus status;

	private Instant publishedAt;

	private Instant submittedAt;

	private String decisionComment;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "decided_by")
	private User decidedBy;

	private Instant decidedAt;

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

	protected Material() {
	}

	// ახალი მასალა ყოველთვის მონახაზია. განყოფილება შემდეგ აღარ იცვლება.
	public Material(String publicId, Section section, User createdBy) {
		this.publicId = publicId;
		this.section = section;
		this.createdBy = createdBy;
		this.status = MaterialStatus.DRAFT;
	}

	public void describe(String title, String description, int academicYear, Semester semester, String coverUrl,
			List<MaterialAuthor> newAuthors) {
		this.title = title;
		this.description = description;
		this.academicYear = academicYear;
		this.semester = semester;
		this.coverUrl = coverUrl;
		authors.clear();
		authors.addAll(newAuthors);
	}

	// ინახება მხოლოდ განყოფილების შესაბამისი ნამუშევარი.
	public void attachWork(String pdfUrl, String audioUrl, String transcript, String videoUrl, Integer durationSeconds,
			List<String> newPhotos) {
		var code = section.getCode();
		this.pdfUrl = code == SectionCode.PRINT_MEDIA ? pdfUrl : null;
		this.audioUrl = code == SectionCode.ON_AIR ? audioUrl : null;
		this.transcript = code == SectionCode.ON_AIR ? transcript : null;
		this.videoUrl = code == SectionCode.TV ? videoUrl : null;
		this.durationSeconds = code == SectionCode.ON_AIR || code == SectionCode.TV ? durationSeconds : null;
		photos.clear();
		if (code == SectionCode.FRAME) {
			photos.addAll(newPhotos);
		}
		photoCount = photos.isEmpty() ? null : photos.size();
	}

	public boolean isComplete() {
		var work = switch (section.getCode()) {
			case PRINT_MEDIA -> pdfUrl != null;
			case ON_AIR -> audioUrl != null;
			case TV -> videoUrl != null;
			case FRAME -> !photos.isEmpty();
		};
		return work && !title.isBlank() && !description.isBlank() && coverUrl != null && !authors.isEmpty();
	}

	public boolean isCreatedBy(long userId) {
		return createdBy != null && createdBy.getId() == userId;
	}

	// გაგზავნილს და გამოქვეყნებულს დამმატებელი პირდაპირ ვეღარ ცვლის.
	public boolean isEditableByCreator() {
		return status == MaterialStatus.DRAFT || status == MaterialStatus.RETURNED;
	}

	public void submit(Instant now) {
		status = MaterialStatus.PENDING;
		submittedAt = now;
	}

	public void withdraw() {
		status = MaterialStatus.DRAFT;
	}

	// ხელახლა გამოქვეყნებისას პირველი თარიღი რჩება.
	public void publish(Instant now) {
		status = MaterialStatus.PUBLISHED;
		decisionComment = null;
		if (publishedAt == null) {
			publishedAt = now;
		}
	}

	public void approve(User reviewer, Instant now) {
		publish(now);
		decidedBy = reviewer;
		decidedAt = now;
	}

	// დაბრუნება ან საბოლოო უარყოფა, ახსნით.
	public void refuse(MaterialStatus decision, String comment, User reviewer, Instant now) {
		status = decision;
		decisionComment = comment;
		decidedBy = reviewer;
		decidedAt = now;
	}

	public void deactivate() {
		status = MaterialStatus.DEACTIVATED;
	}

	public MaterialStatus getStatus() {
		return status;
	}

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

	public Instant getSubmittedAt() {
		return submittedAt;
	}

	public String getDecisionComment() {
		return decisionComment;
	}

	public User getCreatedBy() {
		return createdBy;
	}

	public String getCreatorName() {
		return createdBy == null ? null : createdBy.getFirstName() + " " + createdBy.getLastName();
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
