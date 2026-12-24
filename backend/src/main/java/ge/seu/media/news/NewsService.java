package ge.seu.media.news;

import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.Semester;
import ge.seu.media.material.dto.AuthorResponse;
import ge.seu.media.news.dto.NewsDetailResponse;
import ge.seu.media.news.dto.NewsPageResponse;
import ge.seu.media.news.dto.NewsResponse;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NewsService {

	private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("publishedAt"), Sort.Order.desc("id"));

	private final NewsRepository repository;

	public NewsService(NewsRepository repository) {
		this.repository = repository;
	}

	@Transactional(readOnly = true)
	public NewsPageResponse published(Integer year, Semester semester, Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), NEWEST_FIRST);
		var page = repository.findPublished(year, semester, request);
		return new NewsPageResponse(page.map(this::toResponse).getContent(), page.getNumber(),
				page.getTotalElements(), page.getTotalPages());
	}

	@Transactional(readOnly = true)
	public List<Integer> publishedYears() {
		return repository.findPublishedYears();
	}

	@Transactional(readOnly = true)
	public NewsDetailResponse publishedOne(String publicId) {
		var news = repository.findByPublicIdAndStatus(publicId, NewsStatus.PUBLISHED)
				.orElseThrow(NotFoundException::new);
		return new NewsDetailResponse(toResponse(news), news.getBody());
	}

	private NewsResponse toResponse(News n) {
		var authors = n.getAuthors().stream()
				.map(a -> new AuthorResponse(a.getAuthor().getFirstName(), a.getAuthor().getLastName(), a.getRole(), a.isSupervisor()))
				.toList();
		return new NewsResponse(n.getPublicId(), n.getTitle(), n.getImageUrl(), n.getAcademicYear(), n.getSemester(),
				n.getPublishedAt(), authors);
	}
}
