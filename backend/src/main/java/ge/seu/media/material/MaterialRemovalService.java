package ge.seu.media.material;

import ge.seu.media.audit.AuditAction;
import ge.seu.media.audit.AuditService;
import ge.seu.media.error.ConflictException;
import ge.seu.media.notification.NotificationKind;
import ge.seu.media.notification.NotificationService;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

// მოხსნისა და წაშლის მოთხოვნები. გამომძახებელს მასალა უკვე ჩაკეტილი აქვს და უფლება შემოწმებული.
@Service
@Transactional(propagation = Propagation.MANDATORY)
class MaterialRemovalService {

	private final MaterialRemovalRepository removals;
	private final MaterialRepository materials;
	private final MaterialEditRepository editRows;
	private final MaterialVersionRepository versions;
	private final MaterialEditService edits;
	private final AuditService audit;
	private final NotificationService notifications;

	MaterialRemovalService(MaterialRemovalRepository removals, MaterialRepository materials,
			MaterialEditRepository editRows, MaterialVersionRepository versions, MaterialEditService edits,
			AuditService audit, NotificationService notifications) {
		this.removals = removals;
		this.materials = materials;
		this.editRows = editRows;
		this.versions = versions;
		this.edits = edits;
		this.audit = audit;
		this.notifications = notifications;
	}

	// ერთ მასალას ერთდროულად ერთი მოლოდინში მყოფი მოთხოვნა აქვს. მოიხსნება მხოლოდ გამოქვეყნებული.
	public void request(Material material, RemovalKind kind, long userId) {
		if (material.getStatus() == MaterialStatus.PENDING || edits.isPending(material) || isPending(material)
				|| kind == RemovalKind.DEACTIVATE && material.getStatus() != MaterialStatus.PUBLISHED) {
			throw new ConflictException();
		}
		var removal = removals.findByMaterial(material).orElseGet(() -> new MaterialRemoval(material));
		removal.request(kind, Instant.now());
		removals.save(removal);
		var delete = kind == RemovalKind.DELETE;
		audit.recordMaterial(userId, delete ? AuditAction.DELETE_REQUESTED : AuditAction.DEACTIVATE_REQUESTED, material);
		notifications.decisionNeeded(material,
				delete ? NotificationKind.DELETE_REQUESTED : NotificationKind.DEACTIVATE_REQUESTED);
	}

	public void approve(Material material, long adminId) {
		if (pending(material).getKind() == RemovalKind.DELETE) {
			delete(material, adminId);
		} else {
			deactivate(material, adminId);
		}
	}

	public void returnToCreator(Material material, String comment, long adminId) {
		var removal = pending(material);
		removal.returnWith(comment);
		var delete = removal.getKind() == RemovalKind.DELETE;
		audit.recordMaterial(adminId, delete ? AuditAction.DELETE_RETURNED : AuditAction.DEACTIVATE_RETURNED, material);
		notifications.materialDecided(material,
				delete ? NotificationKind.DELETE_RETURNED : NotificationKind.DEACTIVATE_RETURNED, adminId);
	}

	// ადმინის საკუთარი გადაწყვეტილებაც აქ მოდის: მოხსნის მოთხოვნა, თუ იყო, ამით სრულდება.
	public void deactivate(Material material, long adminId) {
		material.deactivate();
		edits.withdraw(material);
		audit.recordMaterial(adminId, AuditAction.MATERIAL_DEACTIVATED, material);
		removals.findByMaterial(material).filter(r -> r.getKind() == RemovalKind.DEACTIVATE).ifPresent(removal -> {
			if (removal.isPending()) {
				notifications.materialDecided(material, NotificationKind.DEACTIVATE_APPROVED, adminId);
			}
			removals.delete(removal);
		});
	}

	// იშლება მასალა, შესწორება, წინა ვერსიები და მოთხოვნა. ისტორიასა და შეტყობინებებში სათაური რჩება.
	public void delete(Material material, long adminId) {
		audit.recordMaterial(adminId, AuditAction.MATERIAL_DELETED, material);
		notifications.materialDecided(material, NotificationKind.DELETE_APPROVED, adminId);
		editRows.findByMaterial(material).ifPresent(editRows::delete);
		versions.deleteByMaterial(material);
		removals.findByMaterial(material).ifPresent(removals::delete);
		materials.delete(material);
	}

	public void cancel(Material material) {
		findPending(material).ifPresent(removals::delete);
	}

	public boolean isPending(Material material) {
		return findPending(material).isPresent();
	}

	public Optional<MaterialRemoval> findPending(Material material) {
		return removals.findByMaterial(material).filter(MaterialRemoval::isPending);
	}

	private MaterialRemoval pending(Material material) {
		return findPending(material).orElseThrow(ConflictException::new);
	}
}
