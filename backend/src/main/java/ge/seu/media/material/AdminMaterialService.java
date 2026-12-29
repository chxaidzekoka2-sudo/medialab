package ge.seu.media.material;

import ge.seu.media.audit.AuditAction;
import ge.seu.media.audit.AuditService;
import ge.seu.media.error.ConfirmationRequiredException;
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

@Service
public class AdminMaterialService {

	private final MaterialRepository materials;
	private final MaterialWriter writer;
	private final AuditService audit;
	private final NotificationService notifications;
	private final MaterialChanges changes;
	private final MaterialEditService edits;
	private final MaterialRemovalService removals;
	private final MaterialVersionService versions;

	public AdminMaterialService(MaterialRepository materials, MaterialWriter writer, AuditService audit,
			NotificationService notifications, MaterialChanges changes, MaterialEditService edits,
			MaterialRemovalService removals, MaterialVersionService versions) {
		this.materials = materials;
		this.writer = writer;
		this.audit = audit;
		this.notifications = notifications;
		this.changes = changes;
		this.edits = edits;
		this.removals = removals;
		this.versions = versions;
	}

	@Transactional(readOnly = true)
	public AdminMaterialPageResponse list(Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Order.desc("id")));
		var page = materials.findAll(request);
		return changes.page(page);
	}

	@Transactional(readOnly = true)
	public AdminMaterialResponse one(String publicId) {
		return changes.published(materials.findByPublicId(publicId).orElseThrow(NotFoundException::new));
	}

	@Transactional
	public AdminMaterialResponse create(MaterialRequest request, long adminId) {
		var material = writer.create(request, adminId);
		audit.recordMaterial(adminId, AuditAction.MATERIAL_ADDED, material);
		return changes.published(material);
	}

	@Transactional
	public AdminMaterialResponse update(String publicId, MaterialRequest request, long adminId) {
		var material = find(publicId);
		// გაგზავნილი შესწორება დამტკიცებისას ამ ცვლილებას გადაფარავდა: ჯერ ის უნდა გადაწყდეს.
		if (edits.isPending(material)) {
			throw new ConflictException();
		}
		versions.replace(material, adminId, () -> writer.update(material, request));
		// გამოქვეყნებული მასალა არასრული ვერ გახდება; გამონაკლისი ცვლილებას აუქმებს.
		if (material.getStatus() == MaterialStatus.PUBLISHED && !material.isComplete()) {
			throw new IncompleteException();
		}
		audit.recordMaterial(adminId, AuditAction.MATERIAL_EDITED, material);
		return changes.published(material);
	}

	@Transactional
	public void publish(String publicId, long adminId) {
		var material = find(publicId);
		// უარყოფილი საბოლოოა.
		if (material.getStatus() == MaterialStatus.PUBLISHED || material.getStatus() == MaterialStatus.REJECTED) {
			throw new ConflictException();
		}
		if (!material.isComplete()) {
			throw new IncompleteException();
		}
		// გაგზავნილის პირდაპირ გამოქვეყნებაც დამტკიცებაა: დამმატებელი ამას იგებს.
		var submitted = material.getStatus() == MaterialStatus.PENDING;
		material.publish(Instant.now());
		audit.recordMaterial(adminId, AuditAction.MATERIAL_PUBLISHED, material);
		if (submitted) {
			notifications.materialDecided(material, NotificationKind.MATERIAL_APPROVED, adminId);
		}
	}

	@Transactional
	public void deactivate(String publicId, long adminId) {
		var material = find(publicId);
		if (material.getStatus() != MaterialStatus.PUBLISHED) {
			throw new ConflictException();
		}
		removals.deactivate(material, adminId);
	}

	// სტატუსს მნიშვნელობა არ აქვს: ადმინს ამტვირთავის მოთხოვნა არ სჭირდება.
	@Transactional
	public void delete(String publicId, boolean confirmed, long adminId) {
		if (!confirmed) {
			throw new ConfirmationRequiredException();
		}
		removals.delete(find(publicId), adminId);
	}

	private Material find(String publicId) {
		return materials.findForUpdate(publicId).orElseThrow(NotFoundException::new);
	}
}
