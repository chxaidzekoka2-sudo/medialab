package ge.seu.media.material.dto;

// პანელისთვის: ავტორი მეილით, რომ ფორმაში შესწორდეს. საჯაროდ AuthorResponse ბრუნდება.
public record AdminAuthorResponse(String firstName, String lastName, String role, boolean supervisor, String email) {
}
