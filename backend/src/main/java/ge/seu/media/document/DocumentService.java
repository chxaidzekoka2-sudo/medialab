package ge.seu.media.document;

import ge.seu.media.document.dto.DocumentResponse;
import ge.seu.media.file.FileKind;
import ge.seu.media.file.FileService;
import ge.seu.media.user.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentService {

	private final DocumentRepository documents;
	private final FileService files;
	private final UserRepository users;

	public DocumentService(DocumentRepository documents, FileService files, UserRepository users) {
		this.documents = documents;
		this.files = files;
		this.users = users;
	}

	@Transactional(readOnly = true)
	public List<DocumentResponse> current() {
		return documents.findCurrent().stream().map(DocumentResponse::of).toList();
	}

	// წინა ვერსია ბაზაში რჩება, საიტზე კი აღარ იხსნება (FileAccess).
	@Transactional
	public DocumentResponse upload(MultipartFile file, DocumentKind kind, long adminId) {
		var url = files.upload(file, FileKind.DOCUMENT, adminId);
		return DocumentResponse.of(documents.save(new Document(kind, url, users.getReferenceById(adminId))));
	}
}
