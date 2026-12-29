package ge.seu.media.material.dto;

import ge.seu.media.material.Material;
import ge.seu.media.material.MaterialStatus;
import ge.seu.media.material.SectionCode;
import ge.seu.media.material.Semester;
import java.util.List;

public record AdminMaterialResponse(String publicId, SectionCode section, String title, String description,
		int academicYear, Semester semester, MaterialStatus status, String coverUrl, List<AuthorResponse> authors,
		String pdfUrl, String audioUrl, String transcript, String videoUrl, Integer durationSeconds,
		List<String> photos, String decisionComment) {

	public static AdminMaterialResponse of(Material m) {
		var authors = m.getAuthors().stream()
				.map(a -> new AuthorResponse(a.getAuthor().getFirstName(), a.getAuthor().getLastName(), a.getRole(),
						a.isSupervisor()))
				.toList();
		return new AdminMaterialResponse(m.getPublicId(), m.getSection().getCode(), m.getTitle(), m.getDescription(),
				m.getAcademicYear(), m.getSemester(), m.getStatus(), m.getCoverUrl(), authors, m.getPdfUrl(),
				m.getAudioUrl(), m.getTranscript(), m.getVideoUrl(), m.getDurationSeconds(), List.copyOf(m.getPhotos()),
				m.getDecisionComment());
	}
}
