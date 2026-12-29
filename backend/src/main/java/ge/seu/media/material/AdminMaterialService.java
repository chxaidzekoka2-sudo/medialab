package ge.seu.media.material;

import ge.seu.media.error.ConflictException;
import ge.seu.media.error.IncompleteException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.dto.AdminMaterialPageResponse;
import ge.seu.media.material.dto.AdminMaterialResponse;
import ge.seu.media.material.dto.AdminMaterialRow;
import ge.seu.media.material.dto.MaterialRequest;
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

	public AdminMaterialService(MaterialRepository materials, MaterialWriter writer) {
		this.materials = materials;
		this.writer = writer;
	}

	@Transactional(readOnly = true)
	public AdminMaterialPageResponse list(Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Order.desc("id")));
		var page = materials.findAll(request);
		return new AdminMaterialPageResponse(page.map(AdminMaterialRow::of).getContent(), page.getNumber(), page.getTotalPages());
	}

	@Transactional(readOnly = true)
	public AdminMaterialResponse one(String publicId) {
		return AdminMaterialResponse.of(materials.findByPublicId(publicId).orElseThrow(NotFoundException::new));
	}

	@Transactional
	public AdminMaterialResponse create(MaterialRequest request, long adminId) {
		return AdminMaterialResponse.of(writer.create(request, adminId));
	}

	@Transactional
	public AdminMaterialResponse update(String publicId, MaterialRequest request) {
		var material = find(publicId);
		writer.update(material, request);
		// გამოქვეყნებული მასალა არასრული ვერ გახდება; გამონაკლისი ცვლილებას აუქმებს.
		if (material.getStatus() == MaterialStatus.PUBLISHED && !material.isComplete()) {
			throw new IncompleteException();
		}
		return AdminMaterialResponse.of(material);
	}

	@Transactional
	public void publish(String publicId) {
		var material = find(publicId);
		if (material.getStatus() == MaterialStatus.PUBLISHED) {
			throw new ConflictException();
		}
		if (!material.isComplete()) {
			throw new IncompleteException();
		}
		material.publish(Instant.now());
	}

	@Transactional
	public void deactivate(String publicId) {
		var material = find(publicId);
		if (material.getStatus() != MaterialStatus.PUBLISHED) {
			throw new ConflictException();
		}
		material.deactivate();
	}

	private Material find(String publicId) {
		return materials.findForUpdate(publicId).orElseThrow(NotFoundException::new);
	}
}
