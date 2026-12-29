package ge.seu.media.material;

import ge.seu.media.audit.AuditAction;
import ge.seu.media.audit.AuditService;
import ge.seu.media.error.ConflictException;
import ge.seu.media.error.IncompleteException;
import ge.seu.media.material.dto.MaterialRequest;
import ge.seu.media.notification.NotificationKind;
import ge.seu.media.notification.NotificationService;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

// გამოქვეყნებული მასალის შესწორება. გამომძახებელს მასალა უკვე ჩაკეტილი აქვს და უფლება შემოწმებული.
@Service
@Transactional(propagation = Propagation.MANDATORY)
class MaterialEditService {

	private final MaterialEditRepository edits;
	private final MaterialWriter writer;
	private final MaterialVersionService versions;
	private final AuditService audit;
	private final NotificationService notifications;

	MaterialEditService(MaterialEditRepository edits, MaterialWriter writer, MaterialVersionService versions,
			AuditService audit, NotificationService notifications) {
		this.edits = edits;
		this.writer = writer;
		this.versions = versions;
		this.audit = audit;
		this.notifications = notifications;
	}

	public void save(Material material, MaterialRequest request, long userId) {
		var edit = edits.findByMaterial(material).orElseGet(() -> new MaterialEdit(material));
		if (edit.getStatus() == MaterialStatus.PENDING) {
			throw new ConflictException();
		}
		edit.reopen();
		writer.update(edit, request);
		edits.save(edit);
		audit.recordMaterial(userId, AuditAction.EDIT_SAVED, material);
	}

	public void submit(Material material, long userId) {
		var edit = edits.findByMaterial(material).filter(
				e -> e.getStatus() == MaterialStatus.DRAFT || e.getStatus() == MaterialStatus.RETURNED)
				.orElseThrow(ConflictException::new);
		requireComplete(edit);
		edit.submit(Instant.now());
		audit.recordMaterial(userId, AuditAction.EDIT_SUBMITTED, material);
		notifications.decisionNeeded(material, NotificationKind.EDIT_SUBMITTED);
	}

	// ბმული და გამოქვეყნების თარიღი არ იცვლება, ძველი ვერსია ინახება.
	public void approve(Material material, long reviewerId) {
		var edit = pending(material);
		requireComplete(edit);
		versions.replace(material, reviewerId, () -> material.copyFrom(edit));
		edits.delete(edit);
		audit.recordMaterial(reviewerId, AuditAction.EDIT_APPROVED, material);
		notifications.materialDecided(material, NotificationKind.EDIT_APPROVED, reviewerId);
	}

	public void returnToCreator(Material material, String comment, long reviewerId) {
		pending(material).refuse(MaterialStatus.RETURNED, comment);
		audit.recordMaterial(reviewerId, AuditAction.EDIT_RETURNED, material);
		notifications.materialDecided(material, NotificationKind.EDIT_RETURNED, reviewerId);
	}

	// უარყოფილია მხოლოდ შესწორება: მასალა საიტზე რჩება.
	public void reject(Material material, String comment, long reviewerId) {
		pending(material).refuse(MaterialStatus.REJECTED, comment);
		audit.recordMaterial(reviewerId, AuditAction.EDIT_REJECTED, material);
		notifications.materialDecided(material, NotificationKind.EDIT_REJECTED, reviewerId);
	}

	public void withdraw(Material material) {
		findPending(material).ifPresent(MaterialEdit::withdraw);
	}

	public boolean isPending(Material material) {
		return findPending(material).isPresent();
	}

	public Optional<MaterialEdit> findPending(Material material) {
		return edits.findByMaterial(material).filter(edit -> edit.getStatus() == MaterialStatus.PENDING);
	}

	private MaterialEdit pending(Material material) {
		return findPending(material).orElseThrow(ConflictException::new);
	}

	private static void requireComplete(MaterialEdit edit) {
		if (!edit.isComplete()) {
			throw new IncompleteException();
		}
	}
}
