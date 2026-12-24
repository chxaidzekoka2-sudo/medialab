package ge.seu.media.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TokenPasswordRequest(@NotBlank @Size(max = 100) String token, @NotBlank @Size(max = 72) String password) {
}
