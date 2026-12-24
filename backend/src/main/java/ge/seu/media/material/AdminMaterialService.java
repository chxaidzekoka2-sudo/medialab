package ge.seu.media.material;

import ge.seu.media.error.ConflictException;
import ge.seu.media.error.IncompleteException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.dto.AdminMaterialPageResponse;
import ge.seu.media.material.dto.AdminMaterialResponse;
import ge.seu.media.material.dto.AdminMaterialRow;
import ge.seu.media.material.dto.AuthorResponse;
import ge.seu.media.material.dto.MaterialRequest;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminMaterialService {

	private final MaterialRepository materials;
	private final SectionRepository sections;
	private final AuthorService authors;

	public AdminMaterialService(MaterialRepository materials, SectionRepository sections, AuthorService authors) {
		this.materials = materials;
		this.sections = sections;
		this.authors = authors;
	}

	@Transactional(readOnly = true)
	public AdminMaterialPageResponse list(Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Order.desc("id")));
		var page = materials.findAll(request);
		var rows = page.map(m -> new AdminMaterialRow(m.getPublicId(), m.getTitle(), m.getSection().getBrand(),
				m.getStatus(), m.getPublishedAt()));
		return new AdminMaterialPageResponse(rows.getContent(), page.getNumber(), page.getTotalPages());
	}

	@Transactional(readOnly = true)
	public AdminMaterialResponse one(String publicId) {
		return toResponse(find(publicId));
	}

	@Transactional
	public AdminMaterialResponse create(MaterialRequest request) {
		var section = sections.findById(request.section()).orElseThrow(NotFoundException::new);
		var material = new Material(PublicIds.next(), section);
		apply(material, request);
		return toResponse(materials.save(material));
	}

	@Transactional
	public AdminMaterialResponse update(String publicId, MaterialRequest request) {
		var material = find(publicId);
		if (material.getSection().getCode() != request.section()) {
			throw new ConflictException();
		}
		apply(material, request);
		// გამოქვეყნებული მასალა არასრული ვერ გახდება; გამონაკლისი ცვლილებას აუქმებს.
		if (material.getStatus() == MaterialStatus.PUBLISHED && !material.isComplete()) {
			throw new IncompleteException();
		}
		return toResponse(material);
	}

	@Transactional
	public void publish(String publicId) {
		var material = find(publicId);
		if (material.getStatus() == MaterialStatus.PUBLISHED) {
			throw new ConflictException();
		}
		if (!material.isComplete()) {
			throw new IncompleteException();
		}
		material.publish(Instant.now());
	}

	@Transactional
	public void deactivate(String publicId) {
		var material = find(publicId);
		if (material.getStatus() != MaterialStatus.PUBLISHED) {
			throw new ConflictException();
		}
		material.deactivate();
	}

	private Material find(String publicId) {
		return materials.findByPublicId(publicId).orElseThrow(NotFoundException::new);
	}

	private void apply(Material material, MaterialRequest r) {
		material.describe(r.title().strip(), r.description().strip(), r.academicYear(), r.semester(),
				blankToNull(r.coverUrl()), authors.resolve(r.authors()));
		material.attachWork(blankToNull(r.pdfUrl()), blankToNull(r.audioUrl()), blankToNull(r.transcript()),
				blankToNull(r.videoUrl()), r.durationSeconds(), r.photos());
	}

	private static String blankToNull(String value) {
		return value.isBlank() ? null : value.strip();
	}

	private AdminMaterialResponse toResponse(Material m) {
		var list = m.getAuthors().stream()
				.map(a -> new AuthorResponse(a.getAuthor().getFirstName(), a.getAuthor().getLastName(), a.getRole(), a.isSupervisor()))
				.toList();
		return new AdminMaterialResponse(m.getPublicId(), m.getSection().getCode(), m.getTitle(), m.getDescription(),
				m.getAcademicYear(), m.getSemester(), m.getStatus(), m.getCoverUrl(), list, m.getPdfUrl(), m.getAudioUrl(),
				m.getTranscript(), m.getVideoUrl(), m.getDurationSeconds(), List.copyOf(m.getPhotos()));
	}
}
