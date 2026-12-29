package ge.seu.media.material.dto;

import ge.seu.media.material.MaterialAuthor;

// ავტორი ფორმისა და განხილვისთვის, მეილით. საჯარო პასუხში AuthorResponse გამოიყენება.
public record FormAuthorResponse(String firstName, String lastName, String role, boolean supervisor, String email) {

	public static FormAuthorResponse of(MaterialAuthor a) {
		return new FormAuthorResponse(a.getAuthor().getFirstName(), a.getAuthor().getLastName(), a.getRole(),
				a.isSupervisor(), a.getAuthor().getEmail());
	}
}
