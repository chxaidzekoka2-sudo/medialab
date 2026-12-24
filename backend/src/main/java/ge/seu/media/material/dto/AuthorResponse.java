package ge.seu.media.material.dto;

// საჯაროდ მხოლოდ სახელი, გვარი, როლი და ხელმძღვანელობა ჩანს.
public record AuthorResponse(String firstName, String lastName, String role, boolean supervisor) {
}
