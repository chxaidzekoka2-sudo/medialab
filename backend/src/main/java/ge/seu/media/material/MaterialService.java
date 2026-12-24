package ge.seu.media.material;

import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.dto.AuthorResponse;
import ge.seu.media.material.dto.MaterialDetailResponse;
import ge.seu.media.material.dto.MaterialPageResponse;
import ge.seu.media.material.dto.MaterialResponse;
import ge.seu.media.material.dto.SectionResponse;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MaterialService {

	// უახლესიდან. დალაგებას კლიენტი ვერ ცვლის.
	private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("publishedAt"), Sort.Order.desc("id"));

	private final MaterialRepository repository;

	public MaterialService(MaterialRepository repository) {
		this.repository = repository;
	}

	@Transactional(readOnly = true)
	public MaterialPageResponse published(SectionCode section, Integer year, Semester semester, String author,
			boolean home, String profile, Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), NEWEST_FIRST);
		Page<Material> page = repository.findPublished(section, year, semester, normalize(author), home,
				profile == null ? "" : profile.strip(), request);
		return new MaterialPageResponse(page.map(this::toResponse).getContent(), page.getNumber(), page.getSize(),
				page.getTotalElements(), page.getTotalPages());
	}

	@Transactional(readOnly = true)
	public List<Integer> publishedYears(SectionCode section) {
		return repository.findPublishedYears(section);
	}

	@Transactional(readOnly = true)
	public MaterialDetailResponse publishedOne(String publicId) {
		var material = repository.findByPublicIdAndStatus(publicId, MaterialStatus.PUBLISHED)
				.orElseThrow(NotFoundException::new);
		return new MaterialDetailResponse(toResponse(material), material.getAudioUrl(), material.getTranscript(),
				material.getVideoUrl(), List.copyOf(material.getPhotos()), material.getPdfUrl(), material.getBody());
	}

	// ზედმეტი ჰარები და ასოების ზომა ძებნაზე არ მოქმედებს. ცარიელი ნიშნავს „ძებნის გარეშე“.
	private static String normalize(String author) {
		return author == null ? "" : author.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
	}

	private MaterialResponse toResponse(Material m) {
		var section = m.getSection();
		var authors = m.getAuthors().stream()
				.map(a -> new AuthorResponse(a.getAuthor().getFirstName(), a.getAuthor().getLastName(), a.getRole(), a.isSupervisor()))
				.toList();
		return new MaterialResponse(m.getPublicId(),
				new SectionResponse(section.getCode(), section.getBrand(), section.getNameGe()), m.getTitle(),
				m.getDescription(), m.getAcademicYear(), m.getSemester(), m.getPublishedAt(), m.getCoverUrl(),
				m.getDurationSeconds(), m.getPhotoCount(), authors);
	}
}
