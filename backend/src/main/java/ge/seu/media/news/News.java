package ge.seu.media.news;

import ge.seu.media.material.MaterialAuthor;
import ge.seu.media.material.Semester;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.ListIndexBase;

@Entity
@Table(name = "news")
public class News {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String publicId;

	private String title;

	private String body;

	private String imageUrl;

	private int academicYear;

	@Enumerated(EnumType.STRING)
	private Semester semester;

	@Enumerated(EnumType.STRING)
	private NewsStatus status;

	private Instant publishedAt;

	@ElementCollection
	@CollectionTable(name = "news_author", joinColumns = @JoinColumn(name = "news_id"))
	@OrderColumn(name = "position")
	@ListIndexBase(1)
	@BatchSize(size = 50)
	private List<MaterialAuthor> authors = new ArrayList<>();

	protected News() {
	}

	// ახალი სიახლე ყოველთვის მონახაზია.
	public News(String publicId) {
		this.publicId = publicId;
		this.status = NewsStatus.DRAFT;
	}

	public void edit(String title, String body, String imageUrl, int academicYear, Semester semester,
			List<MaterialAuthor> newAuthors) {
		this.title = title;
		this.body = body;
		this.imageUrl = imageUrl;
		this.academicYear = academicYear;
		this.semester = semester;
		authors.clear();
		authors.addAll(newAuthors);
	}

	// ხელახლა გამოქვეყნებისას პირველი თარიღი რჩება.
	public void publish(Instant now) {
		status = NewsStatus.PUBLISHED;
		if (publishedAt == null) {
			publishedAt = now;
		}
	}

	public void deactivate() {
		status = NewsStatus.DEACTIVATED;
	}

	public NewsStatus getStatus() {
		return status;
	}

	public String getPublicId() {
		return publicId;
	}

	public String getTitle() {
		return title;
	}

	public String getBody() {
		return body;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public int getAcademicYear() {
		return academicYear;
	}

	public Semester getSemester() {
		return semester;
	}

	public Instant getPublishedAt() {
		return publishedAt;
	}

	public List<MaterialAuthor> getAuthors() {
		return authors;
	}
}
