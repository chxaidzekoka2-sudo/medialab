package ge.seu.media.material.dto;

import ge.seu.media.material.Material;
import ge.seu.media.material.MaterialContent;
import java.util.List;

public record MaterialDetailResponse(MaterialResponse material, String audioUrl, String transcript, String videoUrl,
		List<String> photos, String pdfUrl, String body) {

	public static MaterialDetailResponse of(Material m) {
		return of(m, m);
	}

	public static MaterialDetailResponse of(Material m, MaterialContent content) {
		return new MaterialDetailResponse(MaterialResponse.of(m, content), content.getAudioUrl(),
				content.getTranscript(), content.getVideoUrl(), List.copyOf(content.getPhotos()), content.getPdfUrl(),
				content.getBody());
	}
}
