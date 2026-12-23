package ge.seu.media.page.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record InfoPageRequest(@NotNull @Valid InfoTextRequest ge, @NotNull @Valid InfoTextRequest en) {
}
