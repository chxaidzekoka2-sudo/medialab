package ge.seu.media.material;

import ge.seu.media.auth.Actor;
import ge.seu.media.error.ConflictException;
import ge.seu.media.error.ForbiddenException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.history.HistoryAction;
import ge.seu.media.history.HistoryService;
import ge.seu.media.material.dto.AdminMaterialPageResponse;
import ge.seu.media.material.dto.AdminMaterialResponse;
import ge.seu.media.material.dto.MaterialRequest;
import java.time.Instant;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// საკუთარი მასალა: ნებისმიერი აქტიური როლი (BRD 7). სხვისი მასალის ნახვა მხოლოდ რედაქტორსა და ადმინს შეუძლია.
@Service
public class PanelMaterialService {

	private final MaterialRepository materials;
	private final SectionRepository sections;
	private final MaterialWriter writer;
	private final HistoryService history;

	public PanelMaterialService(MaterialRepository materials, SectionRepository sections, MaterialWriter writer,
			HistoryService history) {
		this.materials = materials;
		this.sections = sections;
		this.writer = writer;
		this.history = history;
	}

	@Transactional(readOnly = true)
	public AdminMaterialPageResponse mine(Pageable pageable, Actor actor) {
		if (actor.user() == null) {
			return new AdminMaterialPageResponse(java.util.List.of(), 0, 0);
		}
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Order.desc("id")));
		var page = materials.findByCreatedBy(actor.user(), request);
		return new AdminMaterialPageResponse(page.map(writer::toRow).getContent(), page.getNumber(), page.getTotalPages());
	}

	// ამტვირთველი მხოლოდ საკუთარს ხედავს; რედაქტორი – გაგზავნილსაც; ადმინი – ყველას (TD-18.1).
	@Transactional(readOnly = true)
	public AdminMaterialResponse one(String publicId, Actor actor) {
		var material = materials.findByPublicId(publicId).orElseThrow(NotFoundException::new);
		var queued = material.getStatus() == MaterialStatus.PENDING || material.getRequestKind() == RequestKind.EDIT;
		if (!actor.is(material.getCreatedBy()) && !actor.isAdmin() && !(actor.canReview() && queued)) {
			throw new NotFoundException();
		}
		return writer.toResponse(material, actor);
	}

	@Transactional
	public AdminMaterialResponse create(MaterialRequest request, Actor actor) {
		requireUser(actor);
		var section = sections.findById(request.section()).orElseThrow(NotFoundException::new);
		var material = new Material(PublicIds.next(), section, actor.user());
		writer.apply(material, request);
		materials.save(material);
		record(actor, HistoryAction.CREATED, material, null);
		return writer.toResponse(material, actor);
	}

	// მონახაზი და დაბრუნებული იცვლება პირდაპირ; გამოქვეყნებულის შესწორება მოთხოვნად ინახება (BRD 8).
	@Transactional
	public AdminMaterialResponse update(String publicId, MaterialRequest request, Actor actor) {
		var material = own(publicId, actor);
		if (material.getSection().getCode() != request.section()) {
			throw new ConflictException();
		}
		if (material.isEditableByOwner()) {
			writer.apply(material, request);
			record(actor, HistoryAction.UPDATED, material, null);
		} else if (material.getStatus() == MaterialStatus.PUBLISHED) {
			material.request(RequestKind.EDIT, writer.revision(material, request), Instant.now());
			record(actor, HistoryAction.EDIT_REQUESTED, material, null);
		} else {
			throw new ConflictException();
		}
		return writer.toResponse(material, actor);
	}

	@Transactional
	public void submit(String publicId, Actor actor) {
		var material = own(publicId, actor);
		material.submit(Instant.now());
		record(actor, HistoryAction.SUBMITTED, material, null);
	}

	@Transactional
	public void requestDeactivation(String publicId, Actor actor) {
		var material = own(publicId, actor);
		material.request(RequestKind.DEACTIVATE, null, Instant.now());
		record(actor, HistoryAction.DEACTIVATION_REQUESTED, material, null);
	}

	@Transactional
	public void requestDeletion(String publicId, Actor actor) {
		var material = own(publicId, actor);
		material.request(RequestKind.DELETE, null, Instant.now());
		record(actor, HistoryAction.DELETION_REQUESTED, material, null);
	}

	// სხვისი მასალა „არ არსებობს“: ამტვირთველმა სხვისი მასალის არსებობაც არ უნდა გაიგოს (TD-14.26).
	private Material own(String publicId, Actor actor) {
		requireUser(actor);
		var material = materials.findForUpdate(publicId).orElseThrow(NotFoundException::new);
		if (!actor.is(material.getCreatedBy())) {
			throw new NotFoundException();
		}
		return material;
	}

	private static void requireUser(Actor actor) {
		if (actor.user() == null) {
			throw new ForbiddenException();
		}
	}

	private void record(Actor actor, HistoryAction action, Material material, String comment) {
		history.material(actor, action, material.getPublicId(), material.getTitle(), material.getCreatedBy(), comment);
	}
}
