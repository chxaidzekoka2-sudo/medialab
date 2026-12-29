package ge.seu.media.news;

import ge.seu.media.audit.AuditAction;
import ge.seu.media.audit.AuditService;
import ge.seu.media.error.ConfirmationRequiredException;
import ge.seu.media.error.ConflictException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.AuthorService;
import ge.seu.media.material.PublicIds;
import ge.seu.media.material.dto.AuthorResponse;
import ge.seu.media.news.dto.AdminNewsPageResponse;
import ge.seu.media.news.dto.AdminNewsResponse;
import ge.seu.media.news.dto.AdminNewsRow;
import ge.seu.media.news.dto.NewsRequest;
import java.time.Instant;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminNewsService {

	private final NewsRepository news;
	private final AuthorService authors;
	private final AuditService audit;

	public AdminNewsService(NewsRepository news, AuthorService authors, AuditService audit) {
		this.news = news;
		this.authors = authors;
		this.audit = audit;
	}

	@Transactional(readOnly = true)
	public AdminNewsPageResponse list(Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Order.desc("id")));
		var page = news.findAll(request);
		var rows = page.map(n -> new AdminNewsRow(n.getPublicId(), n.getTitle(), n.getStatus(), n.getPublishedAt()));
		return new AdminNewsPageResponse(rows.getContent(), page.getNumber(), page.getTotalPages());
	}

	@Transactional(readOnly = true)
	public AdminNewsResponse one(String publicId) {
		return toResponse(find(publicId));
	}

	@Transactional
	public AdminNewsResponse create(NewsRequest request) {
		var item = new News(PublicIds.next());
		apply(item, request);
		return toResponse(news.save(item));
	}

	@Transactional
	public AdminNewsResponse update(String publicId, NewsRequest request) {
		var item = find(publicId);
		apply(item, request);
		return toResponse(item);
	}

	@Transactional
	public void publish(String publicId) {
		var item = find(publicId);
		if (item.getStatus() == NewsStatus.PUBLISHED) {
			throw new ConflictException();
		}
		item.publish(Instant.now());
	}

	@Transactional
	public void deactivate(String publicId) {
		var item = find(publicId);
		if (item.getStatus() != NewsStatus.PUBLISHED) {
			throw new ConflictException();
		}
		item.deactivate();
	}

	// ისტორიაში სათაური რჩება.
	@Transactional
	public void delete(String publicId, boolean confirmed, long adminId) {
		if (!confirmed) {
			throw new ConfirmationRequiredException();
		}
		var item = find(publicId);
		audit.recordNews(adminId, AuditAction.NEWS_DELETED, item);
		news.delete(item);
	}

	private News find(String publicId) {
		return news.findByPublicId(publicId).orElseThrow(NotFoundException::new);
	}

	private void apply(News item, NewsRequest request) {
		var list = authors.resolve(request.authors());
		var image = request.imageUrl() == null || request.imageUrl().isEmpty() ? null : request.imageUrl();
		item.edit(request.title().strip(), request.body().strip(), image, request.academicYear(), request.semester(), list);
	}

	private AdminNewsResponse toResponse(News n) {
		var list = n.getAuthors().stream()
				.map(a -> new AuthorResponse(a.getAuthor().getFirstName(), a.getAuthor().getLastName(), a.getRole(), a.isSupervisor()))
				.toList();
		return new AdminNewsResponse(n.getPublicId(), n.getTitle(), n.getBody(), n.getImageUrl(), n.getAcademicYear(),
				n.getSemester(), n.getStatus(), list);
	}
}
