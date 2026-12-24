package ge.seu.media.file;

import ge.seu.media.auth.CurrentActor;
import ge.seu.media.file.dto.UploadResponse;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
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
	private final CurrentActor actor;

	public FileController(FileService service, CurrentActor actor) {
		this.service = service;
		this.actor = actor;
	}

	// /panel/** ყველა აქტიური როლისთვისაა (SecurityConfig); სიახლის სურათს და დოკუმენტს მხოლოდ ადმინი ტვირთავს.
	@PostMapping("/panel/files")
	@ResponseStatus(HttpStatus.CREATED)
	public UploadResponse upload(@RequestParam MultipartFile file, @RequestParam FileKind kind) {
		return new UploadResponse(service.upload(file, kind, actor.get()));
	}

	@GetMapping("/files/{name:[0-9a-f-]{36}\\.(?:jpg|png|pdf|svg)}")
	public ResponseEntity<Resource> file(@PathVariable String name) {
		var resource = service.open(name, actor.find().orElse(null));
		var response = ResponseEntity.ok();
		if (name.endsWith(".svg")) {
			// SVG-ს პირდაპირ გახსნისასაც სკრიპტი ვერ გაეშვება.
			response.header("Content-Security-Policy", "default-src 'none'; style-src 'unsafe-inline'; sandbox");
		}
		return response
				.header("X-Content-Type-Options", "nosniff")
				.cacheControl(CacheControl.noCache())
				.contentType(MediaTypeFactory.getMediaType(name).orElse(MediaType.APPLICATION_OCTET_STREAM))
				.body(resource);
	}
}
