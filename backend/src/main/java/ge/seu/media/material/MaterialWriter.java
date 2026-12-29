package ge.seu.media.material;

import ge.seu.media.error.ConflictException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.dto.MaterialRequest;
import ge.seu.media.user.UserRepository;
import org.springframework.stereotype.Component;

// ფორმიდან მასალაში ჩაწერა: ადმინსა და ამტვირთავს საერთო აქვთ.
@Component
class MaterialWriter {

	private final MaterialRepository materials;
	private final SectionRepository sections;
	private final AuthorService authors;
	private final UserRepository users;

	MaterialWriter(MaterialRepository materials, SectionRepository sections, AuthorService authors,
			UserRepository users) {
		this.materials = materials;
		this.sections = sections;
		this.authors = authors;
		this.users = users;
	}

	Material create(MaterialRequest request, long creatorId) {
		var section = sections.findById(request.section()).orElseThrow(NotFoundException::new);
		var material = new Material(PublicIds.next(), section, users.getReferenceById(creatorId));
		fill(material, request);
		return materials.save(material);
	}

	void update(MaterialContent material, MaterialRequest request) {
		if (material.getSection().getCode() != request.section()) {
			throw new ConflictException();
		}
		fill(material, request);
	}

	private void fill(MaterialContent material, MaterialRequest r) {
		material.describe(r.title().strip(), r.description().strip(), r.academicYear(), r.semester(),
				blankToNull(r.coverUrl()), authors.resolve(r.authors()));
		material.attachWork(blankToNull(r.pdfUrl()), blankToNull(r.audioUrl()), blankToNull(r.transcript()),
				blankToNull(r.videoUrl()), r.durationSeconds(), r.photos(), blankToNull(r.body()));
	}

	private static String blankToNull(String value) {
		return value.isBlank() ? null : value.strip();
	}
}
