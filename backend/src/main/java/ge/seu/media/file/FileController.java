package ge.seu.media.file;

import ge.seu.media.auth.AccountPrincipal;
import ge.seu.media.file.dto.UploadResponse;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class FileController {

	private final FileService service;

	public FileController(FileService service) {
		this.service = service;
	}

	// ატვირთვა მხოლოდ დამტკიცებული როლის მქონეს შეუძლია (SecurityConfig).
	@PostMapping("/files")
	@ResponseStatus(HttpStatus.CREATED)
	public UploadResponse upload(@RequestParam MultipartFile file, @RequestParam FileKind kind) {
		return new UploadResponse(service.upload(file, kind));
	}

	@GetMapping("/files/{name:[0-9a-f-]{36}\\.(?:jpg|png|pdf)}")
	public ResponseEntity<Resource> file(@PathVariable String name, Authentication user) {
		var admin = user != null && user.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
		var userId = user != null && user.getPrincipal() instanceof AccountPrincipal me ? me.userId() : null;
		var resource = service.open(name, userId, admin);
		return ResponseEntity.ok()
				.cacheControl(CacheControl.noCache())
				.contentType(MediaTypeFactory.getMediaType(name).orElse(MediaType.APPLICATION_OCTET_STREAM))
				.body(resource);
	}
}
