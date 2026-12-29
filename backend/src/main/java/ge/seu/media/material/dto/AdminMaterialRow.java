package ge.seu.media.material.dto;

import ge.seu.media.material.Material;
import ge.seu.media.material.MaterialStatus;
import java.time.Instant;

public record AdminMaterialRow(String publicId, String title, String sectionBrand, MaterialStatus status,
		Instant publishedAt) {

	public static AdminMaterialRow of(Material m) {
		return new AdminMaterialRow(m.getPublicId(), m.getTitle(), m.getSection().getBrand(), m.getStatus(),
				m.getPublishedAt());
	}
}
