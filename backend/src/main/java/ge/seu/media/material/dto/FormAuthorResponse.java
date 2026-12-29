package ge.seu.media.material.dto;

import ge.seu.media.material.AuthorKind;
import ge.seu.media.material.MaterialAuthor;
import ge.seu.media.material.MaterialContent;
import java.util.List;

// ავტორი ფორმის, განხილვისა და ვერსიებისთვის, პანელის მონაცემებით. საჯარო პასუხში AuthorResponse გამოიყენება.
public record FormAuthorResponse(String firstName, String lastName, String role, boolean supervisor, String email,
		AuthorKind kind, String program, Integer course) {

	public static List<FormAuthorResponse> of(MaterialContent content) {
		return content.getAuthors().stream().map(FormAuthorResponse::of).toList();
	}

	private static FormAuthorResponse of(MaterialAuthor a) {
		return new FormAuthorResponse(a.getAuthor().getFirstName(), a.getAuthor().getLastName(), a.getRole(),
				a.isSupervisor(), a.getAuthor().getEmail(), a.getKind(), a.getProgram(), a.getCourse());
	}
}
