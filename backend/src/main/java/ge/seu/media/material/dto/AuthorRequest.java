package ge.seu.media.material.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// email არასავალდებულოა: ნამუშევარი ამ მომხმარებლის პროფილშიც გამოჩნდება.
public record AuthorRequest(@NotBlank @Size(max = 100) String firstName, @NotBlank @Size(max = 100) String lastName,
		@NotBlank @Size(max = 100) String role, Boolean supervisor,
		@Size(max = 200) String email) {
}
