package ge.seu.media.material.dto;

import ge.seu.media.material.Material;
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
		var section = m.getSection();
		var authors = m.getAuthors().stream()
				.map(a -> new AuthorResponse(a.getAuthor().getFirstName(), a.getAuthor().getLastName(), a.getRole(),
						a.isSupervisor()))
				.toList();
		return new MaterialResponse(m.getPublicId(),
				new SectionResponse(section.getCode(), section.getBrand(), section.getNameGe()), m.getTitle(),
				m.getDescription(), m.getAcademicYear(), m.getSemester(), m.getPublishedAt(), m.getCoverUrl(),
				m.getDurationSeconds(), m.getPhotoCount(), authors);
	}
}
