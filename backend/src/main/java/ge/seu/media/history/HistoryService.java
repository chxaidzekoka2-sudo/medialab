package ge.seu.media.history;

import ge.seu.media.auth.Actor;
import ge.seu.media.history.dto.HistoryPageResponse;
import ge.seu.media.history.dto.HistoryResponse;
import ge.seu.media.user.User;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// ყოველი მოქმედება ჩაიწერება იმავე ტრანზაქციაში: თუ მოქმედება ჩავარდა, ჩანაწერიც არ რჩება.
@Service
public class HistoryService {

	private final HistoryRepository entries;
	private final ApplicationEventPublisher events;

	public HistoryService(HistoryRepository entries, ApplicationEventPublisher events) {
		this.entries = entries;
		this.events = events;
	}

	// მასალაზე მოქმედება. owner: ვინ დაამატა მასალა (შეტყობინების ადრესატი).
	@Transactional
	public void material(Actor actor, HistoryAction action, String publicId, String title, User owner, String comment) {
		save(new HistoryEntry(actor.user(), actor.name(), action, publicId, title, null, comment), owner);
	}

	// მომხმარებელზე მოქმედება (როლი, რეგისტრაცია). actor ცარიელია, როცა მომხმარებელი თავად მოქმედებს.
	@Transactional
	public void user(Actor actor, HistoryAction action, User target) {
		var name = actor == null ? target.getFirstName() + " " + target.getLastName() : actor.name();
		save(new HistoryEntry(actor == null ? target : actor.user(), name, action, null, null, target, null), target);
	}

	@Transactional(readOnly = true)
	public HistoryPageResponse list(Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
				Sort.by(Sort.Order.desc("at"), Sort.Order.desc("id")));
		var page = entries.findAll(request).map(e -> new HistoryResponse(e.getId(), e.getAt(), e.getActorName(),
				e.getAction(), e.getMaterialPublicId(), e.getMaterialTitle(), e.getTargetName(), e.getComment()));
		return new HistoryPageResponse(page.getContent(), page.getNumber(), page.getTotalPages());
	}

	private void save(HistoryEntry entry, User owner) {
		events.publishEvent(new HistoryRecorded(entries.save(entry), owner));
	}
}
