package ge.seu.media.material.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

// ყველა განყოფილება ერთად, იმ რიგით, როგორც საიტზე უნდა ჩანდეს.
public record SectionsRequest(@NotNull List<@NotNull @Valid SectionRequest> sections) {
}
