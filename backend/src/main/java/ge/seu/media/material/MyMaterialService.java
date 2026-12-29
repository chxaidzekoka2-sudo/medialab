package ge.seu.media.material;

import ge.seu.media.audit.AuditAction;
import ge.seu.media.audit.AuditService;
import ge.seu.media.error.ConflictException;
import ge.seu.media.error.IncompleteException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.dto.AdminMaterialPageResponse;
import ge.seu.media.material.dto.AdminMaterialResponse;
import ge.seu.media.material.dto.MaterialRequest;
import ge.seu.media.notification.NotificationKind;
import ge.seu.media.notification.NotificationService;
import java.time.Instant;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// მომხმარებლის საკუთარი მასალები. სხვისი მასალა მისთვის არ არსებობს: პასუხი 404-ია.
@Service
public class MyMaterialService {

	private final MaterialRepository materials;
	private final MaterialWriter writer;
	private final AuditService audit;
	private final NotificationService notifications;
	private final MaterialChanges changes;
	private final MaterialEditService edits;
	private final MaterialRemovalService removals;

	public MyMaterialService(MaterialRepository materials, MaterialWriter writer, AuditService audit,
			NotificationService notifications, MaterialChanges changes, MaterialEditService edits,
			MaterialRemovalService removals) {
		this.materials = materials;
		this.writer = writer;
		this.audit = audit;
		this.notifications = notifications;
		this.changes = changes;
		this.edits = edits;
		this.removals = removals;
	}

	@Transactional(readOnly = true)
	public AdminMaterialPageResponse list(long userId, Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id").descending());
		var page = materials.findByCreatedById(userId, request);
		return changes.page(page);
	}

	@Transactional(readOnly = true)
	public AdminMaterialResponse one(long userId, String publicId) {
		return materials.findByPublicIdAndCreatedById(publicId, userId).map(changes::working)
				.orElseThrow(NotFoundException::new);
	}

	@Transactional
	public AdminMaterialResponse create(long userId, MaterialRequest request) {
		var material = writer.create(request, userId);
		audit.recordMaterial(userId, AuditAction.MATERIAL_ADDED, material);
		return changes.working(material);
	}

	// გამოქვეყნებული მასალა არ იცვლება: ინახება შესწორება, რომელიც დამტკიცებას საჭიროებს.
	@Transactional
	public AdminMaterialResponse update(long userId, String publicId, MaterialRequest request) {
		var material = findEditable(userId, publicId);
		if (material.getStatus() == MaterialStatus.PUBLISHED) {
			edits.save(material, request, userId);
		} else {
			writer.update(material, request);
			audit.recordMaterial(userId, AuditAction.MATERIAL_EDITED, material);
		}
		return changes.working(material);
	}

	@Transactional
	public void submit(long userId, String publicId) {
		var material = findEditable(userId, publicId);
		if (material.getStatus() == MaterialStatus.PUBLISHED) {
			edits.submit(material, userId);
			return;
		}
		if (!material.isComplete()) {
			throw new IncompleteException();
		}
		material.submit(Instant.now());
		audit.recordMaterial(userId, AuditAction.MATERIAL_SUBMITTED, material);
		notifications.decisionNeeded(material, NotificationKind.MATERIAL_SUBMITTED);
	}

	@Transactional
	public void requestRemoval(long userId, String publicId, RemovalKind kind) {
		removals.request(findOwn(userId, publicId), kind, userId);
	}

	// როლის გაუქმებისას მოლოდინში მყოფი მასალა და შესწორება ისევ მონახაზი ხდება, მოხსნისა და წაშლის მოთხოვნა უქმდება.
	@Transactional
	public void withdrawPending(long userId) {
		materials.findPendingForUpdate(userId).forEach(material -> {
			if (material.getStatus() == MaterialStatus.PENDING) {
				material.withdraw();
			}
			edits.withdraw(material);
			removals.cancel(material);
		});
	}

	private Material findOwn(long userId, String publicId) {
		return materials.findForUpdate(publicId).filter(m -> m.isCreatedBy(userId))
				.orElseThrow(NotFoundException::new);
	}

	private Material findEditable(long userId, String publicId) {
		var material = findOwn(userId, publicId);
		if (!material.isEditableByCreator() || removals.isPending(material)) {
			throw new ConflictException();
		}
		return material;
	}
}
