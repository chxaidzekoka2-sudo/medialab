package ge.seu.media.material.dto;

import ge.seu.media.material.Material;
import ge.seu.media.material.MaterialContent;
import ge.seu.media.material.MaterialEdit;
import ge.seu.media.material.MaterialRemoval;
import ge.seu.media.material.ReviewKind;
import java.time.Instant;
import java.util.List;

// changed: შესწორების რომელი ველები განსხვავდება საიტის ვერსიისგან.
// linkedAuthors: მეილიანი ავტორები, რომელთა პროფილშიც ნამუშევარი გამოჩნდება.
public record ReviewResponse(MaterialDetailResponse detail, String creatorName, Instant submittedAt, ReviewKind kind,
		List<String> changed, List<FormAuthorResponse> linkedAuthors) {

	public static ReviewResponse of(Material m) {
		return new ReviewResponse(MaterialDetailResponse.of(m), m.getCreatorName(), m.getSubmittedAt(),
				ReviewKind.MATERIAL, List.of(), linked(m));
	}

	public static ReviewResponse of(MaterialEdit edit) {
		var m = edit.getMaterial();
		return new ReviewResponse(MaterialDetailResponse.of(m, edit), m.getCreatorName(), edit.getSubmittedAt(),
				ReviewKind.EDIT, edit.changedFrom(m), linked(edit));
	}

	public static ReviewResponse of(MaterialRemoval removal) {
		var m = removal.getMaterial();
		return new ReviewResponse(MaterialDetailResponse.of(m), m.getCreatorName(), removal.getRequestedAt(),
				ReviewKind.valueOf(removal.getKind().name()), List.of(), linked(m));
	}

	private static List<FormAuthorResponse> linked(MaterialContent content) {
		return content.getAuthors().stream().filter(a -> a.getAuthor().getEmail() != null).map(FormAuthorResponse::of)
				.toList();
	}
}
