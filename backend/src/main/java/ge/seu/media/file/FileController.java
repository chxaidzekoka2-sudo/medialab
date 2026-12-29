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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
	public UploadResponse upload(@RequestParam MultipartFile file, @RequestParam FileKind kind,
			@AuthenticationPrincipal AccountPrincipal me) {
		return new UploadResponse(service.upload(file, kind, me.userId()));
	}

	@GetMapping("/files/{name:[0-9a-f-]{36}\\.(?:jpg|png|pdf|svg)}")
	public ResponseEntity<Resource> file(@PathVariable String name, Authentication user) {
		var userId = user != null && user.getPrincipal() instanceof AccountPrincipal me ? me.userId() : null;
		var resource = service.open(name, userId, hasRole(user, "ROLE_EDITOR"), hasRole(user, "ROLE_ADMIN"));
		return ResponseEntity.ok()
				.cacheControl(CacheControl.noCache())
				.contentType(MediaTypeFactory.getMediaType(name).orElse(MediaType.APPLICATION_OCTET_STREAM))
				.body(resource);
	}

	private static boolean hasRole(Authentication user, String role) {
		return user != null && user.getAuthorities().stream().anyMatch(a -> role.equals(a.getAuthority()));
	}
}
