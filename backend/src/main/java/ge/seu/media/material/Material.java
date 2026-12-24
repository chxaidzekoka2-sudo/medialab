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
import ge.seu.media.error.ConflictException;
import ge.seu.media.error.IncompleteException;
import ge.seu.media.user.User;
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

	private String body;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "created_by")
	private User createdBy;

	private Instant submittedAt;

	private String decisionComment;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "decided_by")
	private User decidedBy;

	private Instant decidedAt;

	@Enumerated(EnumType.STRING)
	private RequestKind requestKind;

	private Instant requestedAt;

	private String revision;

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
			List<String> newPhotos, String body) {
		var code = section.getCode();
		this.pdfUrl = code == SectionCode.PRINT_MEDIA ? pdfUrl : null;
		this.audioUrl = code == SectionCode.ON_AIR ? audioUrl : null;
		this.transcript = code == SectionCode.ON_AIR ? transcript : null;
		this.videoUrl = code == SectionCode.TV ? videoUrl : null;
		this.durationSeconds = code == SectionCode.ON_AIR || code == SectionCode.TV ? durationSeconds : null;
		this.body = code == SectionCode.STORIES ? body : null;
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
			case STORIES -> body != null;
		};
		return work && !title.isBlank() && !description.isBlank() && coverUrl != null && !authors.isEmpty();
	}

	// ხელახლა გამოქვეყნებისას პირველი თარიღი რჩება.
	public void publish(Instant now) {
		status = MaterialStatus.PUBLISHED;
		if (publishedAt == null) {
			publishedAt = now;
		}
	}

	public void deactivate() {
		status = MaterialStatus.DEACTIVATED;
		clearRequest();
	}

	// ამტვირთველი ასწორებს მხოლოდ მონახაზს ან დაბრუნებულს (გამოქვეყნებულზე შესწორება მოთხოვნაა).
	public boolean isEditableByOwner() {
		return status == MaterialStatus.DRAFT || status == MaterialStatus.RETURNED;
	}

	public void submit(Instant now) {
		if (!isEditableByOwner()) {
			throw new ConflictException();
		}
		if (!isComplete()) {
			throw new IncompleteException();
		}
		status = MaterialStatus.PENDING;
		submittedAt = now;
	}

	// რედაქტორის ან ადმინის გადაწყვეტილება გაგზავნილ მასალაზე.
	public void approve(User by, Instant now) {
		requireStatus(MaterialStatus.PENDING);
		decided(by, null, now);
		publish(now);
	}

	public void sendBack(User by, String comment, Instant now) {
		requireStatus(MaterialStatus.PENDING);
		decided(by, comment, now);
		status = MaterialStatus.RETURNED;
	}

	public void reject(User by, String comment, Instant now) {
		requireStatus(MaterialStatus.PENDING);
		decided(by, comment, now);
		status = MaterialStatus.REJECTED;
	}

	// მოთხოვნა მხოლოდ გამოქვეყნებულზეა (წაშლისა – დეაქტივირებულზეც), ერთდროულად ერთი.
	public void request(RequestKind kind, String revisionJson, Instant now) {
		var allowed = status == MaterialStatus.PUBLISHED
				|| (kind == RequestKind.DELETE && status == MaterialStatus.DEACTIVATED);
		var replacesEdit = kind == RequestKind.EDIT && requestKind == RequestKind.EDIT;
		if (!allowed || (requestKind != null && !replacesEdit)) {
			throw new ConflictException();
		}
		requestKind = kind;
		requestedAt = now;
		revision = revisionJson;
	}

	public void decideRequest(User by, String comment, Instant now) {
		if (requestKind == null) {
			throw new ConflictException();
		}
		decided(by, comment, now);
		clearRequest();
	}

	private void clearRequest() {
		requestKind = null;
		requestedAt = null;
		revision = null;
	}

	private void decided(User by, String comment, Instant now) {
		decidedBy = by;
		decisionComment = comment;
		decidedAt = now;
	}

	private void requireStatus(MaterialStatus expected) {
		if (status != expected) {
			throw new ConflictException();
		}
	}

	public User getCreatedBy() {
		return createdBy;
	}

	public Instant getSubmittedAt() {
		return submittedAt;
	}

	public String getDecisionComment() {
		return decisionComment;
	}

	public Instant getDecidedAt() {
		return decidedAt;
	}

	public RequestKind getRequestKind() {
		return requestKind;
	}

	public Instant getRequestedAt() {
		return requestedAt;
	}

	public String getRevision() {
		return revision;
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

	public String getBody() {
		return body;
	}

	public List<String> getPhotos() {
		return photos;
	}

	public List<MaterialAuthor> getAuthors() {
		return authors;
	}
}
