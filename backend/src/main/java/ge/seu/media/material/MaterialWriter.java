package ge.seu.media.material;

import ge.seu.media.auth.Actor;
import ge.seu.media.error.IncompleteException;
import ge.seu.media.error.InvalidInputException;
import ge.seu.media.material.dto.AdminMaterialResponse;
import ge.seu.media.material.dto.AdminMaterialRow;
import ge.seu.media.material.dto.AdminAuthorResponse;
import ge.seu.media.material.dto.MaterialRequest;
import ge.seu.media.user.User;
import java.util.List;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

// მასალის ველების ჩაწერა და პანელის პასუხი: ადმინს, ამტვირთველსა და რედაქტორს საერთო აქვთ.
@Component
class MaterialWriter {

	private final AuthorService authors;
	private final JsonMapper json;

	MaterialWriter(AuthorService authors, JsonMapper json) {
		this.authors = authors;
		this.json = json;
	}

	void apply(Material material, MaterialRequest r) {
		material.describe(r.title().strip(), r.description().strip(), r.academicYear(), r.semester(),
				blankToNull(r.coverUrl()), authors.resolve(r.authors()));
		material.attachWork(blankToNull(r.pdfUrl()), blankToNull(r.audioUrl()), blankToNull(r.transcript()),
				blankToNull(r.videoUrl()), r.durationSeconds(), r.photos(), blankToNull(r.body()));
	}

	// შესწორება ინახება ისე, როგორც გამოიგზავნა; ჯერ მოწმდება, რომ გამოქვეყნებული მასალა არასრული არ გახდება.
	String revision(Material material, MaterialRequest request) {
		var preview = new Material(material.getPublicId(), material.getSection(), null);
		preview.describe(request.title().strip(), request.description().strip(), request.academicYear(),
				request.semester(), blankToNull(request.coverUrl()), request.authors().stream()
						.map(a -> new MaterialAuthor(new Author(a.firstName().strip(), a.lastName().strip(), authors.email(a)),
								a.role().strip(), Boolean.TRUE.equals(a.supervisor())))
						.toList());
		preview.attachWork(blankToNull(request.pdfUrl()), blankToNull(request.audioUrl()),
				blankToNull(request.transcript()), blankToNull(request.videoUrl()), request.durationSeconds(),
				request.photos(), blankToNull(request.body()));
		if (!preview.isComplete()) {
			throw new IncompleteException();
		}
		return json.writeValueAsString(request);
	}

	MaterialRequest readRevision(Material material) {
		try {
			return json.readValue(material.getRevision(), MaterialRequest.class);
		} catch (JacksonException e) {
			throw new InvalidInputException();
		}
	}

	AdminMaterialResponse toResponse(Material m, Actor viewer) {
		var mine = viewer != null && viewer.is(m.getCreatedBy());
		if (m.getRequestKind() == RequestKind.EDIT) {
			return fromRevision(m, readRevision(m), mine);
		}
		var list = m.getAuthors().stream()
				.map(a -> new AdminAuthorResponse(a.getAuthor().getFirstName(), a.getAuthor().getLastName(), a.getRole(),
						a.isSupervisor(), a.getAuthor().getEmail()))
				.toList();
		return new AdminMaterialResponse(m.getPublicId(), m.getSection().getCode(), m.getTitle(), m.getDescription(),
				m.getAcademicYear(), m.getSemester(), m.getStatus(), m.getCoverUrl(), list, m.getPdfUrl(),
				m.getAudioUrl(), m.getTranscript(), m.getVideoUrl(), m.getDurationSeconds(), List.copyOf(m.getPhotos()),
				m.getBody(), ownerName(m), mine, m.getDecisionComment(), m.getRequestKind());
	}

	AdminMaterialRow toRow(Material m) {
		return new AdminMaterialRow(m.getPublicId(), m.getTitle(), m.getSection().getBrand(), m.getStatus(),
				m.getPublishedAt(), ownerName(m), m.getRequestKind(), m.getDecisionComment());
	}

	static String ownerName(Material m) {
		User owner = m.getCreatedBy();
		return owner == null ? null : owner.getFirstName() + " " + owner.getLastName();
	}

	private AdminMaterialResponse fromRevision(Material m, MaterialRequest r, boolean mine) {
		var list = r.authors().stream()
				.map(a -> new AdminAuthorResponse(a.firstName(), a.lastName(), a.role(), Boolean.TRUE.equals(a.supervisor()),
						authors.email(a)))
				.toList();
		var code = m.getSection().getCode();
		return new AdminMaterialResponse(m.getPublicId(), code, r.title(), r.description(), r.academicYear(),
				r.semester(), m.getStatus(), blankToNull(r.coverUrl()), list, blankToNull(r.pdfUrl()),
				blankToNull(r.audioUrl()), blankToNull(r.transcript()), blankToNull(r.videoUrl()), r.durationSeconds(),
				code == SectionCode.FRAME ? List.copyOf(r.photos()) : List.of(),
				code == SectionCode.STORIES ? blankToNull(r.body()) : null, ownerName(m), mine,
				m.getDecisionComment(), m.getRequestKind());
	}

	static String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value.strip();
	}
}
