package ge.seu.media.material.dto;

import ge.seu.media.material.Material;
import java.time.Instant;

public record ReviewResponse(MaterialDetailResponse detail, String creatorName, Instant submittedAt) {

	public static ReviewResponse of(Material m) {
		return new ReviewResponse(MaterialDetailResponse.of(m), m.getCreatorName(), m.getSubmittedAt());
	}
}
