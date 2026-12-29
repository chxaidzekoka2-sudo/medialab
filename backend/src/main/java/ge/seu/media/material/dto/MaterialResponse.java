package ge.seu.media.material.dto;

import ge.seu.media.material.Material;
import ge.seu.media.material.MaterialContent;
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

	public static MaterialResponse of(Material m) {
		return of(m, m);
	}

	// content: თვითონ მასალა ან მისი შესწორება.
	public static MaterialResponse of(Material m, MaterialContent content) {
		var section = m.getSection();
		var authors = content.getAuthors().stream()
				.map(a -> new AuthorResponse(a.getAuthor().getFirstName(), a.getAuthor().getLastName(), a.getRole(),
						a.isSupervisor()))
				.toList();
		return new MaterialResponse(m.getPublicId(),
				new SectionResponse(section.getCode(), section.getBrand(), section.getNameGe()), content.getTitle(),
				content.getDescription(), content.getAcademicYear(), content.getSemester(), m.getPublishedAt(),
				content.getCoverUrl(),
				content.getDurationSeconds(), content.getPhotoCount(), authors);
	}
}
