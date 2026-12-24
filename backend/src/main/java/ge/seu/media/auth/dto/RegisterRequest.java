package ge.seu.media.auth.dto;

import ge.seu.media.user.Role;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
		@NotBlank @Size(max = 100) String firstName,
		@NotBlank @Size(max = 100) String lastName,
		@NotBlank @Size(max = 200) String email,
		@NotNull @Size(min = 8, max = 72) String password,
		@NotNull Role role,
		@NotNull @AssertTrue Boolean acceptRules) {
}
