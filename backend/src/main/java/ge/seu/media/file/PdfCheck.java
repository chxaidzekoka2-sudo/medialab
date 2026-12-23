package ge.seu.media.file;

import ge.seu.media.error.UploadException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.apache.pdfbox.Loader;
import org.springframework.stereotype.Component;

// PDF უნდა იხსნებოდეს: დაზიანებული ან პაროლით დაცული ფაილი არ მიიღება.
@Component
class PdfCheck {

	void check(byte[] bytes) {
		if (bytes.length < 5 || !new String(bytes, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-")) {
			throw UploadException.unsupportedFormat();
		}
		try (var document = Loader.loadPDF(bytes)) {
			if (document.isEncrypted() || document.getNumberOfPages() == 0) {
				throw UploadException.damaged();
			}
		}
		catch (IOException e) {
			throw UploadException.damaged();
		}
	}
}
