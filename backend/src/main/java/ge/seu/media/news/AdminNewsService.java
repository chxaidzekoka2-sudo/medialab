package ge.seu.media.news;

import ge.seu.media.error.ConflictException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.Author;
import ge.seu.media.material.AuthorRepository;
import ge.seu.media.material.MaterialAuthor;
import ge.seu.media.material.dto.AuthorResponse;
import ge.seu.media.news.dto.AdminNewsPageResponse;
import ge.seu.media.news.dto.AdminNewsResponse;
import ge.seu.media.news.dto.AdminNewsRow;
import ge.seu.media.news.dto.NewsAuthorRequest;
import ge.seu.media.news.dto.NewsRequest;
import java.security.SecureRandom;
import java.time.Instant;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminNewsService {

	private static final String ID_CHARS = "abcdefghijklmnopqrstuvwxyz0123456789";

	private final NewsRepository news;
	private final AuthorRepository authors;
	private final SecureRandom random = new SecureRandom();

	public AdminNewsService(NewsRepository news, AuthorRepository authors) {
		this.news = news;
		this.authors = authors;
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
		var item = new News(newPublicId());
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

	private News find(String publicId) {
		return news.findByPublicId(publicId).orElseThrow(NotFoundException::new);
	}

	private void apply(News item, NewsRequest request) {
		var list = request.authors().stream().map(this::toAuthor).toList();
		var image = request.imageUrl() == null || request.imageUrl().isEmpty() ? null : request.imageUrl();
		item.edit(request.title().strip(), request.body().strip(), image, request.academicYear(), request.semester(), list);
	}

	// იმავე სახელისა და გვარის ავტორი ხელახლა არ იქმნება.
	private MaterialAuthor toAuthor(NewsAuthorRequest request) {
		var firstName = request.firstName().strip();
		var lastName = request.lastName().strip();
		var author = authors.findFirstByFirstNameAndLastNameOrderById(firstName, lastName)
				.orElseGet(() -> authors.save(new Author(firstName, lastName)));
		return new MaterialAuthor(author, request.role().strip());
	}

	private String newPublicId() {
		var id = new StringBuilder();
		for (int i = 0; i < 10; i++) {
			id.append(ID_CHARS.charAt(random.nextInt(ID_CHARS.length())));
		}
		return id.toString();
	}

	private AdminNewsResponse toResponse(News n) {
		var list = n.getAuthors().stream()
				.map(a -> new AuthorResponse(a.getAuthor().getFirstName(), a.getAuthor().getLastName(), a.getRole()))
				.toList();
		return new AdminNewsResponse(n.getPublicId(), n.getTitle(), n.getBody(), n.getImageUrl(), n.getAcademicYear(),
				n.getSemester(), n.getStatus(), list);
	}
}
