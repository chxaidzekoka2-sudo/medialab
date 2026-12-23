package ge.seu.media.news.dto;

import ge.seu.media.material.Semester;
import ge.seu.media.material.dto.AuthorRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record NewsRequest(
		@NotBlank @Size(max = 200) String title,
		@NotBlank @Size(max = 20000) String body,
		// ცარიელი, https ბმული ან საიტის შიდა გზა.
		@Size(max = 500) @Pattern(regexp = "|https://\\S+|/(?!/)\\S*") String imageUrl,
		@NotNull @Min(2000) @Max(2100) Integer academicYear,
		@NotNull Semester semester,
		@NotEmpty @Size(max = 10) List<@NotNull @Valid AuthorRequest> authors) {
}
