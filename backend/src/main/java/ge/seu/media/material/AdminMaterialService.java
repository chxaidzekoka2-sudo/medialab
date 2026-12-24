package ge.seu.media.material;

import ge.seu.media.auth.Actor;
import ge.seu.media.error.ConflictException;
import ge.seu.media.error.IncompleteException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.history.HistoryAction;
import ge.seu.media.history.HistoryService;
import ge.seu.media.material.dto.AdminMaterialPageResponse;
import ge.seu.media.material.dto.AdminMaterialResponse;
import ge.seu.media.material.dto.MaterialRequest;
import ge.seu.media.material.dto.QueuePageResponse;
import ge.seu.media.material.dto.QueueRow;
import java.time.Instant;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// მხოლოდ ადმინისტრატორი: ყველა მასალა, პირდაპირ გამოქვეყნება, დეაქტივაცია, წაშლა და ამ მოთხოვნების გადაწყვეტა.
@Service
public class AdminMaterialService {

	private final MaterialRepository materials;
	private final SectionRepository sections;
	private final MaterialWriter writer;
	private final HistoryService history;

	public AdminMaterialService(MaterialRepository materials, SectionRepository sections, MaterialWriter writer,
			HistoryService history) {
		this.materials = materials;
		this.sections = sections;
		this.writer = writer;
		this.history = history;
	}

	@Transactional(readOnly = true)
	public AdminMaterialPageResponse list(Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Order.desc("id")));
		var page = materials.findAll(request);
		return new AdminMaterialPageResponse(page.map(writer::toRow).getContent(), page.getNumber(), page.getTotalPages());
	}

	@Transactional(readOnly = true)
	public AdminMaterialResponse one(String publicId, Actor actor) {
		return writer.toResponse(find(publicId), actor);
	}

	@Transactional
	public AdminMaterialResponse create(MaterialRequest request, Actor actor) {
		var section = sections.findById(request.section()).orElseThrow(NotFoundException::new);
		var material = new Material(PublicIds.next(), section, actor.user());
		writer.apply(material, request);
		materials.save(material);
		record(actor, HistoryAction.CREATED, material, null);
		return writer.toResponse(material, actor);
	}

	// ადმინის შესწორება მაშინვე მოქმედებს; ღია შესწორების მოთხოვნა ამით უქმდება.
	@Transactional
	public AdminMaterialResponse update(String publicId, MaterialRequest request, Actor actor) {
		var material = find(publicId);
		if (material.getSection().getCode() != request.section()) {
			throw new ConflictException();
		}
		writer.apply(material, request);
		// გამოქვეყნებული მასალა არასრული ვერ გახდება; გამონაკლისი ცვლილებას აუქმებს.
		if (material.getStatus() == MaterialStatus.PUBLISHED && !material.isComplete()) {
			throw new IncompleteException();
		}
		if (material.getRequestKind() == RequestKind.EDIT) {
			material.decideRequest(actor.user(), null, Instant.now());
		}
		record(actor, HistoryAction.UPDATED, material, null);
		return writer.toResponse(material, actor);
	}

	// ადმინის მასალას დადასტურება არ სჭირდება (BRD 8). უარყოფილი მასალა აღარ ქვეყნდება.
	@Transactional
	public void publish(String publicId, Actor actor) {
		var material = findForUpdate(publicId);
		if (material.getStatus() == MaterialStatus.PUBLISHED || material.getStatus() == MaterialStatus.REJECTED) {
			throw new ConflictException();
		}
		if (!material.isComplete()) {
			throw new IncompleteException();
		}
		material.publish(Instant.now());
		record(actor, HistoryAction.PUBLISHED, material, null);
	}

	@Transactional
	public void deactivate(String publicId, Actor actor) {
		var material = findForUpdate(publicId);
		if (material.getStatus() != MaterialStatus.PUBLISHED) {
			throw new ConflictException();
		}
		material.deactivate();
		record(actor, HistoryAction.DEACTIVATED, material, null);
	}

	// წაშლილი მასალა სრულად ქრება (BRD 5); ისტორიაში სათაური რჩება.
	@Transactional
	public void delete(String publicId, Actor actor) {
		var material = findForUpdate(publicId);
		record(actor, HistoryAction.DELETED, material, null);
		materials.delete(material);
	}

	@Transactional(readOnly = true)
	public QueuePageResponse removalRequests(Pageable pageable) {
		var page = materials.findRemovalRequests(PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()));
		var rows = page.map(m -> new QueueRow(m.getPublicId(), m.getTitle(), m.getSection().getBrand(),
				MaterialWriter.ownerName(m), m.getRequestKind().name(), m.getRequestedAt()));
		return new QueuePageResponse(rows.getContent(), page.getNumber(), page.getTotalPages(), page.getTotalElements());
	}

	// დეაქტივაციის ან წაშლის მოთხოვნის დადასტურება.
	@Transactional
	public void approveRequest(String publicId, Actor actor) {
		var material = findForUpdate(publicId);
		switch (material.getRequestKind()) {
			case DEACTIVATE -> {
				material.decideRequest(actor.user(), null, Instant.now());
				material.deactivate();
				record(actor, HistoryAction.DEACTIVATED, material, null);
			}
			case DELETE -> {
				record(actor, HistoryAction.DELETED, material, null);
				materials.delete(material);
			}
			case null, default -> throw new ConflictException();
		}
	}

	// უარი: მასალა უცვლელად რჩება (BRD 5).
	@Transactional
	public void declineRequest(String publicId, String comment, Actor actor) {
		var material = findForUpdate(publicId);
		var kind = material.getRequestKind();
		if (kind != RequestKind.DEACTIVATE && kind != RequestKind.DELETE) {
			throw new ConflictException();
		}
		material.decideRequest(actor.user(), comment.strip(), Instant.now());
		record(actor, HistoryAction.REQUEST_DECLINED, material, comment.strip());
	}

	private void record(Actor actor, HistoryAction action, Material material, String comment) {
		history.material(actor, action, material.getPublicId(), material.getTitle(), material.getCreatedBy(), comment);
	}

	private Material find(String publicId) {
		return materials.findByPublicId(publicId).orElseThrow(NotFoundException::new);
	}

	private Material findForUpdate(String publicId) {
		return materials.findForUpdate(publicId).orElseThrow(NotFoundException::new);
	}
}
