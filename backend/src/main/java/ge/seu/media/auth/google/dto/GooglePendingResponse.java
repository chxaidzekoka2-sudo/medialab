package ge.seu.media.auth.google.dto;

// მხოლოდ თავისივე სესიაში ჩანს: რომელი მეილით ასრულებს რეგისტრაციას.
public record GooglePendingResponse(String email, String firstName, String lastName) {
}
