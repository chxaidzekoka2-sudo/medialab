package ge.seu.media.file;

import ge.seu.media.auth.RateLimiter;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.error.UploadException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileService {

	static final String PREFIX = "/api/files/";

	private final FileStorage storage;
	private final ImageProcessor images;
	private final PdfCheck pdf;
	private final SvgCleaner svg;
	private final FileAccess access;
	private final RateLimiter limiter;

	public FileService(FileStorage storage, ImageProcessor images, PdfCheck pdf, SvgCleaner svg, FileAccess access,
			RateLimiter limiter) {
		this.storage = storage;
		this.images = images;
		this.pdf = pdf;
		this.svg = svg;
		this.access = access;
		this.limiter = limiter;
	}

	public String upload(MultipartFile file, FileKind kind, long userId) {
		limiter.checkUpload(userId);
		if (file.getSize() > kind.maxBytes()) {
			throw UploadException.tooLarge();
		}
		try {
			var bytes = file.getBytes();
			String extension;
			if (kind.isPdf()) {
				pdf.check(bytes);
				extension = "pdf";
			}
			else if (kind == FileKind.LOGO && !images.isPng(bytes)) {
				bytes = svg.clean(bytes);
				extension = "svg";
			}
			else {
				var image = images.process(bytes, kind);
				bytes = image.content();
				extension = image.extension();
			}
			var name = UUID.randomUUID() + "." + extension;
			storage.save(name, new ByteArrayInputStream(bytes));
			return PREFIX + name;
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	// გამოუქვეყნებელი მასალის ფაილი სხვისთვის არ არსებობს. userId null-ია, როცა მნახველი შესული არ არის.
	public Resource open(String name, Long userId, boolean editor, boolean admin) {
		if (!admin && !access.allows(PREFIX + name, userId, editor)) {
			throw new NotFoundException();
		}
		return storage.find(name).orElseThrow(NotFoundException::new);
	}
}
