package ge.seu.media.news.dto;

import ge.seu.media.material.Semester;
import ge.seu.media.material.dto.AuthorResponse;
import java.time.Instant;
import java.util.List;

public record NewsResponse(String publicId, String title, String imageUrl, int academicYear, Semester semester,
		Instant publishedAt, List<AuthorResponse> authors) {
}
