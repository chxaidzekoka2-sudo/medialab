package ge.seu.media.error;

import org.springframework.http.HttpStatus;

// ატვირთული ფაილი დასაშვებ ზღვრებში არ ჯდება.
public class UploadException extends RuntimeException {

	private final HttpStatus status;
	private final String code;

	private UploadException(HttpStatus status, String code) {
		this.status = status;
		this.code = code;
	}

	public static UploadException tooLarge() {
		return new UploadException(HttpStatus.CONTENT_TOO_LARGE, "TOO_LARGE");
	}

	public static UploadException unsupportedFormat() {
		return new UploadException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_FORMAT");
	}

	public static UploadException tooSmall() {
		return new UploadException(HttpStatus.UNPROCESSABLE_CONTENT, "IMAGE_TOO_SMALL");
	}

	public static UploadException damaged() {
		return new UploadException(HttpStatus.UNPROCESSABLE_CONTENT, "DAMAGED_FILE");
	}

	public HttpStatus status() {
		return status;
	}

	public String code() {
		return code;
	}
}
