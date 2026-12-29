package ge.seu.media.file;

import ge.seu.media.error.UploadException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Component;

// ფორმატი შიგთავსით მოწმდება. სურათი თავიდან იწერება: EXIF (მათ შორის გადაღების ადგილი) იშლება.
@Component
class ImageProcessor {

	record Image(byte[] content, String extension) {
	}

	private static final Set<String> FORMATS = Set.of("jpeg", "png", "webp");
	private static final long MAX_PIXELS = 50_000_000; // უფრო დიდი სურათი მეხსიერებას ავსებს

	boolean isPng(byte[] bytes) {
		return bytes.length > 4 && bytes[0] == (byte) 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G';
	}

	Image process(byte[] bytes, FileKind kind) {
		try (var input = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
			var readers = ImageIO.getImageReaders(input);
			if (!readers.hasNext()) {
				throw UploadException.unsupportedFormat();
			}
			ImageReader reader = readers.next();
			var format = reader.getFormatName().toLowerCase();
			try {
				if (!FORMATS.contains(format)) {
					throw UploadException.unsupportedFormat();
				}
				reader.setInput(input);
				if ((long) reader.getWidth(0) * reader.getHeight(0) > MAX_PIXELS) {
					throw UploadException.tooLarge();
				}
			}
			finally {
				reader.dispose();
			}
		}
		catch (IOException e) {
			throw UploadException.damaged();
		}
		return rewrite(bytes, kind);
	}

	private Image rewrite(byte[] bytes, FileKind kind) {
		try {
			// EXIF-ის მობრუნება გათვალისწინებულია, შემდეგ მეტამონაცემი აღარ რჩება.
			var image = Thumbnails.of(new ByteArrayInputStream(bytes)).scale(1).asBufferedImage();
			if (!kind.isLargeEnough(image.getWidth(), image.getHeight())) {
				throw UploadException.tooSmall();
			}
			// გამჭვირვალე სურათი და ლოგო PNG რჩება, დანარჩენი JPEG ხდება.
			var extension = kind == FileKind.LOGO || image.getColorModel().hasAlpha() ? "png" : "jpg";
			var output = new ByteArrayOutputStream();
			var builder = Thumbnails.of(image).scale(1).outputFormat(extension);
			if (extension.equals("jpg")) {
				builder.outputQuality(0.9);
			}
			builder.toOutputStream(output);
			return new Image(output.toByteArray(), extension);
		}
		catch (IOException e) {
			throw UploadException.damaged();
		}
	}
}
