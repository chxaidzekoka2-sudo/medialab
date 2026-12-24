package ge.seu.media.material.dto;

import java.util.List;

public record MaterialDetailResponse(MaterialResponse material, String audioUrl, String transcript, String videoUrl,
		List<String> photos, String pdfUrl, String body) {
}
