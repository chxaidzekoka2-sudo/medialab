package ge.seu.media.material.dto;

import ge.seu.media.material.MaterialStatus;
import ge.seu.media.material.SectionCode;
import ge.seu.media.material.Semester;
import java.util.List;

public record AdminMaterialResponse(String publicId, SectionCode section, String title, String description,
		int academicYear, Semester semester, MaterialStatus status, String coverUrl, List<AuthorResponse> authors,
		String pdfUrl, String audioUrl, String transcript, String videoUrl, Integer durationSeconds,
		List<String> photos) {
}
