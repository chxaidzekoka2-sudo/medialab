package ge.seu.media.document.dto;

import ge.seu.media.document.Document;
import ge.seu.media.document.DocumentKind;
import java.time.Instant;

public record DocumentResponse(DocumentKind kind, String url, Instant uploadedAt) {

	public static DocumentResponse of(Document document) {
		return new DocumentResponse(document.getKind(), document.getUrl(), document.getUploadedAt());
	}
}
