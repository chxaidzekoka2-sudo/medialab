package ge.seu.media.material.dto;

import ge.seu.media.material.MaterialStatus;
import ge.seu.media.material.RequestKind;
import ge.seu.media.material.SectionCode;
import ge.seu.media.material.Semester;
import java.util.List;

// პანელის მასალა. შესწორების მოთხოვნისას (requestKind = EDIT) ველებში შესწორებული ვერსიაა.
public record AdminMaterialResponse(String publicId, SectionCode section, String title, String description,
		int academicYear, Semester semester, MaterialStatus status, String coverUrl, List<AdminAuthorResponse> authors,
		String pdfUrl, String audioUrl, String transcript, String videoUrl, Integer durationSeconds,
		List<String> photos, String body, String ownerName, boolean mine, String decisionComment, RequestKind requestKind) {
}
