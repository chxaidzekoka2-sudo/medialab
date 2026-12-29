package ge.seu.media.material.dto;

import ge.seu.media.material.SectionCode;
import ge.seu.media.material.Semester;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

// ცარიელი ველი დასაშვებია მონახაზში; სისრულე გამოქვეყნებისას მოწმდება.
public record MaterialRequest(
		@NotNull SectionCode section,
		@NotBlank @Size(max = 200) String title,
		@NotNull @Size(max = 20000) String description,
		@NotNull @Min(2000) @Max(2100) Integer academicYear,
		@NotNull Semester semester,
		@NotNull @Size(max = 500) @Pattern(regexp = FILE) String coverUrl,
		@NotNull @Size(max = 10) List<@NotNull @Valid AuthorRequest> authors,
		@NotNull @Size(max = 500) @Pattern(regexp = FILE) String pdfUrl,
		@NotNull @Size(max = 500) @Pattern(regexp = SOUNDCLOUD) String audioUrl,
		@NotNull @Size(max = 100000) String transcript,
		@NotNull @Size(max = 500) @Pattern(regexp = YOUTUBE) String videoUrl,
		@Min(1) @Max(86400) Integer durationSeconds,
		@NotNull @Size(max = 60) List<@NotBlank @Size(max = 500) @Pattern(regexp = FILE) String> photos,
		@NotNull @Size(max = 100000) String body) {

	// ცარიელი, https ბმული ან საიტის შიდა გზა.
	static final String FILE = "|https://\\S+|/(?!/)\\S*";

	// ფლეერი მხოლოდ SoundCloud-ის ერთ ჩანაწერს რთავს; ფლეილისტი და მოკლე ბმული არ მიიღება.
	static final String SOUNDCLOUD = "|https://(www\\.|m\\.)?soundcloud\\.com/[\\w-]+/(?!(sets|tracks|albums|likes|reposts)([/?#]|$))[\\w-]+(/s-\\w+)?/?([?#]\\S*)?";

	// ფლეერი მხოლოდ YouTube-ს აჩვენებს.
	static final String YOUTUBE = "|https://(www\\.|m\\.)?(youtube\\.com/(watch\\?(\\S*&)?v=|embed/|shorts/|live/)|youtu\\.be/)[\\w-]{11}([?&#]\\S*)?";
}
