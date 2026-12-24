package ge.seu.media.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ForgotRequest(@NotBlank @Size(max = 200) String email) {
}
