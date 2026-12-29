package ge.seu.media.material.dto;

import ge.seu.media.material.Material;
import ge.seu.media.material.MaterialEdit;
import ge.seu.media.material.MaterialRemoval;
import ge.seu.media.material.ReviewKind;
import java.time.Instant;
import java.util.List;

// changed: შესწორების რომელი ველები განსხვავდება საიტის ვერსიისგან.
// authors: პანელის მონაცემებით, რომლებიც საიტზე არ ჩანს.
public record ReviewResponse(MaterialDetailResponse detail, String creatorName, Instant submittedAt, ReviewKind kind,
		List<String> changed, List<FormAuthorResponse> authors) {

	public static ReviewResponse of(Material m) {
		return new ReviewResponse(MaterialDetailResponse.of(m), m.getCreatorName(), m.getSubmittedAt(),
				ReviewKind.MATERIAL, List.of(), FormAuthorResponse.of(m));
	}

	public static ReviewResponse of(MaterialEdit edit) {
		var m = edit.getMaterial();
		return new ReviewResponse(MaterialDetailResponse.of(m, edit), m.getCreatorName(), edit.getSubmittedAt(),
				ReviewKind.EDIT, edit.changedFrom(m), FormAuthorResponse.of(edit));
	}

	public static ReviewResponse of(MaterialRemoval removal) {
		var m = removal.getMaterial();
		return new ReviewResponse(MaterialDetailResponse.of(m), m.getCreatorName(), removal.getRequestedAt(),
				ReviewKind.valueOf(removal.getKind().name()), List.of(), FormAuthorResponse.of(m));
	}
}
