package ge.seu.media.file;

import ge.seu.media.auth.Actor;
import ge.seu.media.error.ForbiddenException;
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
	private final PublishedFiles published;

	public FileService(FileStorage storage, ImageProcessor images, PdfCheck pdf, PublishedFiles published) {
		this.storage = storage;
		this.images = images;
		this.pdf = pdf;
		this.published = published;
	}

	public String upload(MultipartFile file, FileKind kind, Actor actor) {
		if (kind.adminOnly() && !actor.isAdmin()) {
			throw new ForbiddenException();
		}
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
			else if (kind == FileKind.LOGO && SvgCheck.isSvg(bytes)) {
				SvgCheck.check(bytes);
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

	// გამოუქვეყნებელი მასალის ფაილს ხედავს ადმინი, რედაქტორი (დასადასტურებლად) და მასალის ავტორი.
	// სხვისთვის ის არ არსებობს.
	public Resource open(String name, Actor viewer) {
		var url = PREFIX + name;
		var allowed = viewer != null && viewer.canReview() || published.contains(url)
				|| viewer != null && viewer.userId() != null && published.ownedBy(url, viewer.userId());
		if (!allowed) {
			throw new NotFoundException();
		}
		return storage.find(name).orElseThrow(NotFoundException::new);
	}
}
