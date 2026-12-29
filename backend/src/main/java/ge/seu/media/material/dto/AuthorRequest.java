package ge.seu.media.material.dto;

import ge.seu.media.material.AuthorKind;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// email არასავალდებულოა: ნამუშევარი ამ მომხმარებლის პროფილშიც გამოჩნდება.
// kind, program და course მხოლოდ პანელში ჩანს.
public record AuthorRequest(@NotBlank @Size(max = 100) String firstName, @NotBlank @Size(max = 100) String lastName,
		@NotBlank @Size(max = 100) String role, Boolean supervisor,
		@Size(max = 200) String email, AuthorKind kind, @Size(max = 200) String program,
		@Min(1) @Max(6) Integer course) {
}
