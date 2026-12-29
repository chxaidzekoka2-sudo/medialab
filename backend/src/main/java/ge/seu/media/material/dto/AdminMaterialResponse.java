package ge.seu.media.material.dto;

import ge.seu.media.material.Material;
import ge.seu.media.material.MaterialContent;
import ge.seu.media.material.MaterialStatus;
import ge.seu.media.material.SectionCode;
import ge.seu.media.material.Semester;
import java.util.List;

public record AdminMaterialResponse(String publicId, SectionCode section, String title, String description,
		int academicYear, Semester semester, MaterialStatus status, String coverUrl, List<AuthorResponse> authors,
		String pdfUrl, String audioUrl, String transcript, String videoUrl, Integer durationSeconds,
		List<String> photos, String body, String decisionComment, ChangeResponse change) {

	// content: თვითონ მასალა ან მისი შესწორება.
	public static AdminMaterialResponse of(Material m, MaterialContent content, ChangeResponse change) {
		var authors = content.getAuthors().stream()
				.map(a -> new AuthorResponse(a.getAuthor().getFirstName(), a.getAuthor().getLastName(), a.getRole(),
						a.isSupervisor()))
				.toList();
		return new AdminMaterialResponse(m.getPublicId(), m.getSection().getCode(), content.getTitle(),
				content.getDescription(), content.getAcademicYear(), content.getSemester(), m.getStatus(),
				content.getCoverUrl(), authors, content.getPdfUrl(), content.getAudioUrl(), content.getTranscript(),
				content.getVideoUrl(), content.getDurationSeconds(), List.copyOf(content.getPhotos()),
				content.getBody(), m.getDecisionComment(), change);
	}
}
