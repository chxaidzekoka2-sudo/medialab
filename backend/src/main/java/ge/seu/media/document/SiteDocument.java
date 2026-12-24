package ge.seu.media.document;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "site_document")
public class SiteDocument {

	@Id
	@Enumerated(EnumType.STRING)
	private DocumentCode code;

	private String fileUrl;

	private Instant updatedAt;

	protected SiteDocument() {
	}

	public SiteDocument(DocumentCode code) {
		this.code = code;
	}

	public void replace(String fileUrl, Instant now) {
		this.fileUrl = fileUrl;
		this.updatedAt = now;
	}

	public DocumentCode getCode() {
		return code;
	}

	public String getFileUrl() {
		return fileUrl;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
