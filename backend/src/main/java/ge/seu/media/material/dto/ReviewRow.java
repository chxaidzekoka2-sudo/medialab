package ge.seu.media.material.dto;

import ge.seu.media.material.RemovalKind;
import ge.seu.media.material.ReviewKind;
import java.time.Instant;

public record ReviewRow(String publicId, String title, String sectionBrand, String creatorName, Instant submittedAt,
		ReviewKind kind) {

	// ბაზის მოთხოვნისთვის (MaterialRepository.findPending).
	public ReviewRow(String publicId, String title, String sectionBrand, String firstName, String lastName,
			Instant submittedAt, Long editId, RemovalKind removal) {
		this(publicId, title, sectionBrand, firstName == null ? null : firstName + " " + lastName, submittedAt,
				removal != null ? ReviewKind.valueOf(removal.name()) : editId != null ? ReviewKind.EDIT : ReviewKind.MATERIAL);
	}
}
