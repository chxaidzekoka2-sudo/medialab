package ge.seu.media.material;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// მასალის შინაარსი: ერთნაირია თვითონ მასალასა და მის შესწორებაში.
@MappedSuperclass
public abstract class MaterialContent {

	private String title;

	private String description;

	private Integer academicYear;

	@Enumerated(EnumType.STRING)
	private Semester semester;

	private String coverUrl;

	private Integer durationSeconds;

	private Integer photoCount;

	private String audioUrl;

	private String transcript;

	private String videoUrl;

	private String pdfUrl;

	// SEU Stories-ის სტატიის ტექსტი.
	private String body;

	public abstract Section getSection();

	public abstract List<String> getPhotos();

	public abstract List<MaterialAuthor> getAuthors();

	public void describe(String title, String description, int academicYear, Semester semester, String coverUrl,
			List<MaterialAuthor> newAuthors) {
		this.title = title;
		this.description = description;
		this.academicYear = academicYear;
		this.semester = semester;
		this.coverUrl = coverUrl;
		getAuthors().clear();
		getAuthors().addAll(newAuthors);
	}

	// ინახება მხოლოდ განყოფილების შესაბამისი ნამუშევარი.
	public void attachWork(String pdfUrl, String audioUrl, String transcript, String videoUrl, Integer durationSeconds,
			List<String> newPhotos, String body) {
		var code = getSection().getCode();
		this.pdfUrl = code == SectionCode.PRINT_MEDIA ? pdfUrl : null;
		this.audioUrl = code == SectionCode.ON_AIR ? audioUrl : null;
		this.transcript = code == SectionCode.ON_AIR ? transcript : null;
		this.videoUrl = code == SectionCode.TV ? videoUrl : null;
		this.durationSeconds = code == SectionCode.ON_AIR || code == SectionCode.TV ? durationSeconds : null;
		this.body = code == SectionCode.STORIES ? body : null;
		getPhotos().clear();
		if (code == SectionCode.FRAME) {
			getPhotos().addAll(newPhotos);
		}
		photoCount = getPhotos().isEmpty() ? null : getPhotos().size();
	}

	public boolean isComplete() {
		var work = switch (getSection().getCode()) {
			case PRINT_MEDIA -> pdfUrl != null;
			case ON_AIR -> audioUrl != null;
			case TV -> videoUrl != null;
			case FRAME -> !getPhotos().isEmpty();
			case STORIES -> body != null;
		};
		return work && !title.isBlank() && !description.isBlank() && coverUrl != null && !getAuthors().isEmpty();
	}

	void copyFrom(MaterialContent other) {
		describe(other.title, other.description, other.academicYear, other.semester, other.coverUrl,
				List.copyOf(other.getAuthors()));
		attachWork(other.pdfUrl, other.audioUrl, other.transcript, other.videoUrl, other.durationSeconds,
				List.copyOf(other.getPhotos()), other.body);
	}

	// რომელი ველები განსხვავდება; სახელები ფორმის ველებს ემთხვევა.
	public List<String> changedFrom(MaterialContent other) {
		var changed = new ArrayList<String>();
		check(changed, "title", title, other.title);
		check(changed, "description", description, other.description);
		check(changed, "coverUrl", coverUrl, other.coverUrl);
		check(changed, "academicYear", academicYear, other.academicYear);
		check(changed, "semester", semester, other.semester);
		check(changed, "authors", authorKeys(), other.authorKeys());
		check(changed, "pdfUrl", pdfUrl, other.pdfUrl);
		check(changed, "audioUrl", audioUrl, other.audioUrl);
		check(changed, "transcript", transcript, other.transcript);
		check(changed, "videoUrl", videoUrl, other.videoUrl);
		check(changed, "durationSeconds", durationSeconds, other.durationSeconds);
		check(changed, "body", body, other.body);
		check(changed, "photos", List.copyOf(getPhotos()), List.copyOf(other.getPhotos()));
		return changed;
	}

	private static void check(List<String> changed, String field, Object mine, Object others) {
		if (!Objects.equals(mine, others)) {
			changed.add(field);
		}
	}

	private List<List<Object>> authorKeys() {
		return getAuthors().stream()
				.map(a -> List.<Object>of(a.getAuthor().getFirstName(), a.getAuthor().getLastName(),
						String.valueOf(a.getAuthor().getEmail()), a.getRole(), a.isSupervisor())).toList();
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
}
