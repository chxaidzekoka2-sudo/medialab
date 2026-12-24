package ge.seu.media.auth.google.dto;

import ge.seu.media.user.Role;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// ახალი მომხმარებელი Google-ით: სახელი (Google-იდან შევსებული, შესწორებადი), როლი და წესების მიღება.
public record GoogleCompleteRequest(@NotBlank @Size(max = 100) String firstName, @NotBlank @Size(max = 100) String lastName,
		@NotNull Role role, @NotNull @AssertTrue Boolean acceptRules) {
}
