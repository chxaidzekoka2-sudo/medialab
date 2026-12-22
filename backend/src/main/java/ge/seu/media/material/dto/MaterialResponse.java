package ge.seu.media.material.dto;

import ge.seu.media.material.Semester;
import java.time.Instant;
import java.util.List;

public record MaterialResponse(
		String publicId,
		SectionResponse section,
		String title,
		String description,
		int academicYear,
		Semester semester,
		Instant publishedAt,
		String coverUrl,
		Integer durationSeconds,
		Integer photoCount,
		List<AuthorResponse> authors) {
}
