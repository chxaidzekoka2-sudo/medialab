package ge.seu.media.material;

import ge.seu.media.audit.AuditAction;
import ge.seu.media.audit.AuditService;
import ge.seu.media.error.ConflictException;
import ge.seu.media.error.IncompleteException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.dto.ReviewPageResponse;
import ge.seu.media.material.dto.ReviewResponse;
import ge.seu.media.material.dto.ReviewRow;
import ge.seu.media.notification.NotificationKind;
import ge.seu.media.notification.NotificationService;
import ge.seu.media.user.Role;
import ge.seu.media.user.User;
import ge.seu.media.user.UserRepository;
import java.time.Instant;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// გაგზავნილი მასალების განხილვა. რედაქტორისთვის საკუთარი მასალა აქ არ არსებობს, ადმინს ყველა უჩანს.
@Service
public class MaterialReviewService {

	private final MaterialRepository materials;
	private final UserRepository users;
	private final AuditService audit;
	private final NotificationService notifications;

	public MaterialReviewService(MaterialRepository materials, UserRepository users, AuditService audit,
			NotificationService notifications) {
		this.materials = materials;
		this.users = users;
		this.audit = audit;
		this.notifications = notifications;
	}

	// ძველი მოთხოვნა პირველია.
	@Transactional(readOnly = true)
	public ReviewPageResponse list(long reviewerId, Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("submittedAt", "id"));
		var page = materials.findPending(reviewerId, reviewer(reviewerId).getRole() == Role.ADMIN, request);
		return new ReviewPageResponse(page.map(ReviewRow::of).getContent(), page.getNumber(), page.getTotalPages());
	}

	@Transactional(readOnly = true)
	public ReviewResponse one(long reviewerId, String publicId) {
		var reviewer = reviewer(reviewerId);
		return materials.findByPublicIdAndStatus(publicId, MaterialStatus.PENDING)
				.filter(material -> canReview(reviewer, material))
				.map(ReviewResponse::of)
				.orElseThrow(NotFoundException::new);
	}

	@Transactional
	public void approve(long reviewerId, String publicId) {
		var reviewer = reviewer(reviewerId);
		var material = findPending(reviewer, publicId);
		if (!material.isComplete()) {
			throw new IncompleteException();
		}
		material.approve(reviewer, Instant.now());
		audit.recordMaterial(reviewerId, AuditAction.MATERIAL_APPROVED, material);
		notifications.materialDecided(material, NotificationKind.MATERIAL_APPROVED, reviewerId);
	}

	@Transactional
	public void returnToCreator(long reviewerId, String publicId, String comment) {
		var reviewer = reviewer(reviewerId);
		var material = findPending(reviewer, publicId);
		material.refuse(MaterialStatus.RETURNED, comment.strip(), reviewer, Instant.now());
		audit.recordMaterial(reviewerId, AuditAction.MATERIAL_RETURNED, material);
		notifications.materialDecided(material, NotificationKind.MATERIAL_RETURNED, reviewerId);
	}

	@Transactional
	public void reject(long reviewerId, String publicId, String comment) {
		var reviewer = reviewer(reviewerId);
		var material = findPending(reviewer, publicId);
		material.refuse(MaterialStatus.REJECTED, comment.strip(), reviewer, Instant.now());
		audit.recordMaterial(reviewerId, AuditAction.MATERIAL_REJECTED, material);
		notifications.materialDecided(material, NotificationKind.MATERIAL_REJECTED, reviewerId);
	}

	// ჩაკეტვით: ერთ მასალაზე ორი სხვადასხვა გადაწყვეტილება ვერ ჩაიწერება.
	private Material findPending(User reviewer, String publicId) {
		var material = materials.findForUpdate(publicId).filter(m -> canReview(reviewer, m))
				.orElseThrow(NotFoundException::new);
		if (material.getStatus() != MaterialStatus.PENDING) {
			throw new ConflictException();
		}
		return material;
	}

	private static boolean canReview(User reviewer, Material material) {
		return reviewer.getRole() == Role.ADMIN || !material.isCreatedBy(reviewer.getId());
	}

	private User reviewer(long id) {
		return users.findById(id).orElseThrow(NotFoundException::new);
	}
}
