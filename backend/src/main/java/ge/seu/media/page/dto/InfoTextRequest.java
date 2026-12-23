package ge.seu.media.page.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InfoTextRequest(@NotBlank @Size(max = 200) String title, @NotBlank @Size(max = 20000) String body) {
}
