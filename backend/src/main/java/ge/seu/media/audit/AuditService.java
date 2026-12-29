package ge.seu.media.audit;

import ge.seu.media.audit.dto.AuditPageResponse;
import ge.seu.media.audit.dto.AuditResponse;
import ge.seu.media.material.Material;
import ge.seu.media.news.News;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

	private final AuditRepository entries;
	private final UserRepository users;

	public AuditService(AuditRepository entries, UserRepository users) {
		this.entries = entries;
		this.users = users;
	}

	// MANDATORY: ჩანაწერი მხოლოდ თვითონ ცვლილების ტრანზაქციაში ინახება, ან ორივე, ან არც ერთი.
	@Transactional(propagation = Propagation.MANDATORY)
	public void record(long actorId, AuditAction action, User user) {
		entries.save(new AuditEntry(users.getReferenceById(actorId), action, user));
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void recordSystem(AuditAction action, User user) {
		entries.save(new AuditEntry(null, action, user));
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void recordMaterial(long actorId, AuditAction action, Material material) {
		entries.save(new AuditEntry(users.getReferenceById(actorId), action, material));
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void recordNews(long actorId, AuditAction action, News news) {
		entries.save(new AuditEntry(users.getReferenceById(actorId), action, news));
	}

	// ახალი პირველია.
	@Transactional(readOnly = true)
	public AuditPageResponse list(Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id").descending());
		var page = entries.findAll(request);
		return new AuditPageResponse(page.map(AuditResponse::of).getContent(), page.getNumber(), page.getTotalPages());
	}
}
