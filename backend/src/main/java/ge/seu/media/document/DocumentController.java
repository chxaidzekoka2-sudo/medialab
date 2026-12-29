package ge.seu.media.document;

import ge.seu.media.auth.AccountPrincipal;
import ge.seu.media.document.dto.DocumentResponse;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class DocumentController {

	private final DocumentService service;

	public DocumentController(DocumentService service) {
		this.service = service;
	}

	// საჯარო: ბოლო ვერსიები (მაქსიმუმ ორი, ამიტომ გვერდებად არ იყოფა).
	@GetMapping("/documents")
	public List<DocumentResponse> current() {
		return service.current();
	}

	// /admin/** მხოლოდ ADMIN როლისთვისაა (SecurityConfig).
	@PostMapping("/admin/documents")
	@ResponseStatus(HttpStatus.CREATED)
	public DocumentResponse upload(@RequestParam MultipartFile file, @RequestParam DocumentKind kind,
			@AuthenticationPrincipal AccountPrincipal admin) {
		return service.upload(file, kind, admin.userId());
	}
}
