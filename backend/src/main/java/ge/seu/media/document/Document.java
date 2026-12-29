package ge.seu.media.document;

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
@Table(name = "document")
public class Document {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	private DocumentKind kind;

	private String url;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "uploaded_by")
	private User uploadedBy;

	private Instant uploadedAt;

	protected Document() {
	}

	Document(DocumentKind kind, String url, User uploadedBy) {
		this.kind = kind;
		this.url = url;
		this.uploadedBy = uploadedBy;
		this.uploadedAt = Instant.now();
	}

	public DocumentKind getKind() {
		return kind;
	}

	public String getUrl() {
		return url;
	}

	public Instant getUploadedAt() {
		return uploadedAt;
	}
}
