package ge.seu.media.material.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// ლოგო მხოლოდ ჩვენთან ატვირთული ფაილია (FileKind.LOGO) ან ცარიელი.
public record SectionRequest(@NotBlank @Size(max = 100) String brand, @NotBlank @Size(max = 100) String nameGe,
		@NotNull @Min(1) @Max(99) Integer position,
		@NotNull @Pattern(regexp = "|/api/files/[0-9a-f-]{36}\\.(png|svg|jpg)") String logoUrl) {
}
