package ge.seu.media.material.dto;

import ge.seu.media.material.SectionCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// logoUrl ცარიელია ან ჩვენთან ატვირთული SVG ან PNG.
public record SectionRequest(
		@NotNull SectionCode code,
		@NotBlank @Size(max = 30) String brand,
		@NotBlank @Size(max = 30) String nameGe,
		@NotNull @Pattern(regexp = "|/api/files/[0-9a-f-]{36}\\.(svg|png)") String logoUrl) {
}
