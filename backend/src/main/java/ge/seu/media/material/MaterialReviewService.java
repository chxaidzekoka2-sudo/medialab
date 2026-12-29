package ge.seu.media.material;

import ge.seu.media.audit.AuditAction;
import ge.seu.media.audit.AuditService;
import ge.seu.media.error.ConflictException;
import ge.seu.media.error.IncompleteException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.dto.ReviewPageResponse;
import ge.seu.media.material.dto.ReviewResponse;
import ge.seu.media.notification.NotificationKind;
import ge.seu.media.notification.NotificationService;
import ge.seu.media.user.Role;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// გაგზავნილი მასალების განხილვა. რედაქტორისთვის საკუთარი მასალა აქ არ არსებობს, ადმინს ყველა უჩანს.
@Service
public class MaterialReviewService {

	private final MaterialRepository materials;
	private final UserRepository users;
	private final AuditService audit;
	private final NotificationService notifications;
	private final MaterialEditService edits;
	private final MaterialRemovalService removals;

	public MaterialReviewService(MaterialRepository materials, UserRepository users, AuditService audit,
			NotificationService notifications, MaterialEditService edits, MaterialRemovalService removals) {
		this.materials = materials;
		this.users = users;
		this.audit = audit;
		this.notifications = notifications;
		this.edits = edits;
		this.removals = removals;
	}

	// ძველი მოთხოვნა პირველია.
	@Transactional(readOnly = true)
	public ReviewPageResponse list(long reviewerId, Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
		var page = materials.findPending(reviewerId, isAdmin(reviewer(reviewerId)), request);
		return new ReviewPageResponse(page.getContent(), page.getNumber(), page.getTotalPages());
	}

	@Transactional(readOnly = true)
	public ReviewResponse one(long reviewerId, String publicId) {
		var reviewer = reviewer(reviewerId);
		return materials.findByPublicId(publicId).filter(material -> canReview(reviewer, material))
				.flatMap(material -> pending(reviewer, material)).orElseThrow(NotFoundException::new);
	}

	@Transactional
	public void approve(long reviewerId, String publicId, ReviewKind kind) {
		var reviewer = reviewer(reviewerId);
		var material = findPending(reviewer, publicId, kind);
		switch (kind) {
			case MATERIAL -> {
				if (!material.isComplete()) {
					throw new IncompleteException();
				}
				material.approve(reviewer, Instant.now());
				audit.recordMaterial(reviewerId, AuditAction.MATERIAL_APPROVED, material);
				notifications.materialDecided(material, NotificationKind.MATERIAL_APPROVED, reviewerId);
			}
			case EDIT -> edits.approve(material, reviewerId);
			case DEACTIVATE, DELETE -> removals.approve(material, reviewerId);
		}
	}

	@Transactional
	public void returnToCreator(long reviewerId, String publicId, ReviewKind kind, String comment) {
		var reviewer = reviewer(reviewerId);
		var material = findPending(reviewer, publicId, kind);
		switch (kind) {
			case MATERIAL -> {
				material.refuse(MaterialStatus.RETURNED, comment.strip(), reviewer, Instant.now());
				audit.recordMaterial(reviewerId, AuditAction.MATERIAL_RETURNED, material);
				notifications.materialDecided(material, NotificationKind.MATERIAL_RETURNED, reviewerId);
			}
			case EDIT -> edits.returnToCreator(material, comment.strip(), reviewerId);
			case DEACTIVATE, DELETE -> removals.returnToCreator(material, comment.strip(), reviewerId);
		}
	}

	@Transactional
	public void reject(long reviewerId, String publicId, ReviewKind kind, String comment) {
		var reviewer = reviewer(reviewerId);
		var material = findPending(reviewer, publicId, kind);
		switch (kind) {
			case MATERIAL -> {
				material.refuse(MaterialStatus.REJECTED, comment.strip(), reviewer, Instant.now());
				audit.recordMaterial(reviewerId, AuditAction.MATERIAL_REJECTED, material);
				notifications.materialDecided(material, NotificationKind.MATERIAL_REJECTED, reviewerId);
			}
			case EDIT -> edits.reject(material, comment.strip(), reviewerId);
			// მოხსნისა და წაშლის მოთხოვნა მხოლოდ მტკიცდება ან შენიშვნით ბრუნდება.
			case DEACTIVATE, DELETE -> throw new ConflictException();
		}
	}

	// ჩაკეტვით: ერთ მასალაზე ორი სხვადასხვა გადაწყვეტილება ვერ ჩაიწერება.
	private Material findPending(User reviewer, String publicId, ReviewKind kind) {
		var material = materials.findForUpdate(publicId).filter(m -> canReview(reviewer, m))
				.orElseThrow(NotFoundException::new);
		if (pending(reviewer, material).filter(review -> review.kind() == kind).isEmpty()) {
			throw new ConflictException();
		}
		return material;
	}

	// რა ელოდება ამ მასალაზე გადაწყვეტილებას; მოხსნასა და წაშლას მხოლოდ ადმინი ხედავს.
	private Optional<ReviewResponse> pending(User reviewer, Material material) {
		if (material.getStatus() == MaterialStatus.PENDING) {
			return Optional.of(ReviewResponse.of(material));
		}
		return edits.findPending(material).map(ReviewResponse::of)
				.or(() -> isAdmin(reviewer) ? removals.findPending(material).map(ReviewResponse::of) : Optional.empty());
	}

	private static boolean isAdmin(User reviewer) {
		return reviewer.getRole() == Role.ADMIN;
	}

	private static boolean canReview(User reviewer, Material material) {
		return isAdmin(reviewer) || !material.isCreatedBy(reviewer.getId());
	}

	private User reviewer(long id) {
		return users.findById(id).orElseThrow(NotFoundException::new);
	}
}
