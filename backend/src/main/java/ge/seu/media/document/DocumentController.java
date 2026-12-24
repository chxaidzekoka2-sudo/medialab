package ge.seu.media.document;

import ge.seu.media.document.dto.DocumentRequest;
import ge.seu.media.document.dto.DocumentResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// GET /documents საჯაროა (საიტის ქვედა ნაწილი, რეგისტრაცია); /admin/** მხოლოდ ADMIN-ისთვის.
@RestController
public class DocumentController {

	private final DocumentService service;

	public DocumentController(DocumentService service) {
		this.service = service;
	}

	@GetMapping("/documents")
	public List<DocumentResponse> list() {
		return service.list();
	}

	@PutMapping("/admin/documents/{code}")
	public DocumentResponse replace(@PathVariable DocumentCode code, @Valid @RequestBody DocumentRequest request) {
		return service.replace(code, request.url());
	}

	@DeleteMapping("/admin/documents/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void remove(@PathVariable DocumentCode code) {
		service.remove(code);
	}
}
