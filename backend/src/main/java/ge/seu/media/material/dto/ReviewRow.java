package ge.seu.media.material.dto;

import ge.seu.media.material.Material;
import java.time.Instant;

public record ReviewRow(String publicId, String title, String sectionBrand, String creatorName, Instant submittedAt) {

	public static ReviewRow of(Material m) {
		return new ReviewRow(m.getPublicId(), m.getTitle(), m.getSection().getBrand(), m.getCreatorName(),
				m.getSubmittedAt());
	}
}
