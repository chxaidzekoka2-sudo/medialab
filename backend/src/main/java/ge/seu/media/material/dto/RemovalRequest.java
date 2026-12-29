package ge.seu.media.material.dto;

import ge.seu.media.material.RemovalKind;
import jakarta.validation.constraints.NotNull;

public record RemovalRequest(@NotNull RemovalKind kind) {
}
