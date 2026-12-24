package ge.seu.media.material.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthorRequest(@NotBlank @Size(max = 100) String firstName, @NotBlank @Size(max = 100) String lastName,
		@NotBlank @Size(max = 100) String role, Boolean supervisor,
		// არასავალდებულო SEU-ს მეილი პროფილთან მისაბმელად (BRD 9). დომენს AuthorService ამოწმებს.
		@Size(max = 254) String email) {
}
