package ge.seu.media.document;

import ge.seu.media.document.dto.DocumentResponse;
import ge.seu.media.error.NotFoundException;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentService {

	private final SiteDocumentRepository documents;

	public DocumentService(SiteDocumentRepository documents) {
		this.documents = documents;
	}

	// ჯერ აუტვირთავი დოკუმენტი სიაში არ ჩანს.
	@Transactional(readOnly = true)
	public List<DocumentResponse> list() {
		return documents.findAllByOrderByCode().stream().map(DocumentService::toResponse).toList();
	}

	@Transactional
	public DocumentResponse replace(DocumentCode code, String url) {
		var document = documents.findById(code).orElseGet(() -> new SiteDocument(code));
		document.replace(url, Instant.now());
		return toResponse(documents.save(document));
	}

	@Transactional
	public void remove(DocumentCode code) {
		documents.delete(documents.findById(code).orElseThrow(NotFoundException::new));
	}

	private static DocumentResponse toResponse(SiteDocument d) {
		return new DocumentResponse(d.getCode(), d.getFileUrl(), d.getUpdatedAt());
	}
}
