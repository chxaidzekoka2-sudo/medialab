package ge.seu.media.news.dto;

import ge.seu.media.material.Semester;
import ge.seu.media.material.dto.AuthorResponse;
import ge.seu.media.news.NewsStatus;
import java.util.List;

public record AdminNewsResponse(String publicId, String title, String body, String imageUrl, int academicYear,
		Semester semester, NewsStatus status, List<AuthorResponse> authors) {
}
