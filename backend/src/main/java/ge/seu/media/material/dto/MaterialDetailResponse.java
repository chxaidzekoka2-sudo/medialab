package ge.seu.media.material.dto;

import ge.seu.media.material.Material;
import java.util.List;

public record MaterialDetailResponse(MaterialResponse material, String audioUrl, String transcript, String videoUrl,
		List<String> photos, String pdfUrl) {

	public static MaterialDetailResponse of(Material m) {
		return new MaterialDetailResponse(MaterialResponse.of(m), m.getAudioUrl(), m.getTranscript(), m.getVideoUrl(),
				List.copyOf(m.getPhotos()), m.getPdfUrl());
	}
}
