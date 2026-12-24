package ge.seu.media.material;

import ge.seu.media.auth.Actor;
import ge.seu.media.error.ConflictException;
import ge.seu.media.error.ForbiddenException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.history.HistoryAction;
import ge.seu.media.history.HistoryService;
import ge.seu.media.material.dto.QueuePageResponse;
import ge.seu.media.material.dto.QueueRow;
import java.time.Instant;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// გამოქვეყნებისა და შესწორების მოთხოვნები: წყვეტს რედაქტორი ან ადმინი. საკუთარს რედაქტორი ვერ წყვეტს (BRD 8).
@Service
public class ReviewService {

	private final MaterialRepository materials;
	private final MaterialWriter writer;
	private final HistoryService history;

	public ReviewService(MaterialRepository materials, MaterialWriter writer, HistoryService history) {
		this.materials = materials;
		this.writer = writer;
		this.history = history;
	}

	@Transactional(readOnly = true)
	public QueuePageResponse queue(Pageable pageable, Actor actor) {
		requireReviewer(actor);
		var exclude = actor.isAdmin() ? null : actor.userId();
		var page = materials.findReviewQueue(exclude, PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()));
		var rows = page.map(m -> m.getRequestKind() == RequestKind.EDIT
				? new QueueRow(m.getPublicId(), m.getTitle(), m.getSection().getBrand(), MaterialWriter.ownerName(m),
						"EDIT", m.getRequestedAt())
				: new QueueRow(m.getPublicId(), m.getTitle(), m.getSection().getBrand(), MaterialWriter.ownerName(m),
						"PUBLISH", m.getSubmittedAt()));
		return new QueuePageResponse(rows.getContent(), page.getNumber(), page.getTotalPages(), page.getTotalElements());
	}

	@Transactional
	public void approve(String publicId, Actor actor) {
		var material = decidable(publicId, actor);
		var now = Instant.now();
		if (material.getRequestKind() == RequestKind.EDIT) {
			writer.apply(material, writer.readRevision(material));
			material.decideRequest(actor.user(), null, now);
			record(actor, HistoryAction.EDIT_APPROVED, material, null);
		} else {
			material.approve(actor.user(), now);
			record(actor, HistoryAction.APPROVED, material, null);
		}
	}

	// შესასწორებლად დაბრუნება. შესწორების მოთხოვნისას საიტზე ძველი ვერსია უცვლელად რჩება.
	@Transactional
	public void sendBack(String publicId, String comment, Actor actor) {
		var material = decidable(publicId, actor);
		var now = Instant.now();
		if (material.getRequestKind() == RequestKind.EDIT) {
			material.decideRequest(actor.user(), comment.strip(), now);
			record(actor, HistoryAction.EDIT_RETURNED, material, comment.strip());
		} else {
			material.sendBack(actor.user(), comment.strip(), now);
			record(actor, HistoryAction.RETURNED, material, comment.strip());
		}
	}

	// საბოლოო უარი. შესწორების მოთხოვნაზე უარი ძველ ვერსიას ტოვებს.
	@Transactional
	public void reject(String publicId, String comment, Actor actor) {
		var material = decidable(publicId, actor);
		var now = Instant.now();
		if (material.getRequestKind() == RequestKind.EDIT) {
			material.decideRequest(actor.user(), comment.strip(), now);
			record(actor, HistoryAction.EDIT_RETURNED, material, comment.strip());
		} else {
			material.reject(actor.user(), comment.strip(), now);
			record(actor, HistoryAction.REJECTED, material, comment.strip());
		}
	}

	private Material decidable(String publicId, Actor actor) {
		requireReviewer(actor);
		var material = materials.findForUpdate(publicId).orElseThrow(NotFoundException::new);
		var queued = material.getStatus() == MaterialStatus.PENDING || material.getRequestKind() == RequestKind.EDIT;
		if (!queued) {
			throw new ConflictException();
		}
		if (!actor.isAdmin() && actor.is(material.getCreatedBy())) {
			throw new ForbiddenException();
		}
		return material;
	}

	private static void requireReviewer(Actor actor) {
		if (!actor.canReview()) {
			throw new ForbiddenException();
		}
	}

	private void record(Actor actor, HistoryAction action, Material material, String comment) {
		history.material(actor, action, material.getPublicId(), material.getTitle(), material.getCreatedBy(), comment);
	}
}
