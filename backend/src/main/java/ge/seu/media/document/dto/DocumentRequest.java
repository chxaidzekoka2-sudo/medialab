package ge.seu.media.document.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

// მხოლოდ ჩვენთან ატვირთული PDF (FileKind.DOCUMENT): შიგთავსი და ზომა ატვირთვისას შემოწმდა.
public record DocumentRequest(@NotNull @Pattern(regexp = "/api/files/[0-9a-f-]{36}\\.pdf") String url) {
}
