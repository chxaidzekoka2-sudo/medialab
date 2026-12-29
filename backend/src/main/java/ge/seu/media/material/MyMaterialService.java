package ge.seu.media.material;

import ge.seu.media.error.ConflictException;
import ge.seu.media.error.IncompleteException;
import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.dto.AdminMaterialPageResponse;
import ge.seu.media.material.dto.AdminMaterialResponse;
import ge.seu.media.material.dto.AdminMaterialRow;
import ge.seu.media.material.dto.MaterialRequest;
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

	public MyMaterialService(MaterialRepository materials, MaterialWriter writer) {
		this.materials = materials;
		this.writer = writer;
	}

	@Transactional(readOnly = true)
	public AdminMaterialPageResponse list(long userId, Pageable pageable) {
		var request = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id").descending());
		var page = materials.findByCreatedById(userId, request);
		return new AdminMaterialPageResponse(page.map(AdminMaterialRow::of).getContent(), page.getNumber(),
				page.getTotalPages());
	}

	@Transactional(readOnly = true)
	public AdminMaterialResponse one(long userId, String publicId) {
		return materials.findByPublicIdAndCreatedById(publicId, userId).map(AdminMaterialResponse::of)
				.orElseThrow(NotFoundException::new);
	}

	@Transactional
	public AdminMaterialResponse create(long userId, MaterialRequest request) {
		return AdminMaterialResponse.of(writer.create(request, userId));
	}

	@Transactional
	public AdminMaterialResponse update(long userId, String publicId, MaterialRequest request) {
		var material = findEditable(userId, publicId);
		writer.update(material, request);
		return AdminMaterialResponse.of(material);
	}

	@Transactional
	public void submit(long userId, String publicId) {
		var material = findEditable(userId, publicId);
		if (!material.isComplete()) {
			throw new IncompleteException();
		}
		material.submit();
	}

	// როლის გაუქმებისას მოლოდინში მყოფი მასალები ისევ მონახაზი ხდება.
	@Transactional
	public void withdrawPending(long userId) {
		materials.findPendingForUpdate(userId).forEach(Material::withdraw);
	}

	private Material findEditable(long userId, String publicId) {
		var material = materials.findForUpdate(publicId).filter(m -> m.isCreatedBy(userId))
				.orElseThrow(NotFoundException::new);
		if (!material.isEditableByCreator()) {
			throw new ConflictException();
		}
		return material;
	}
}
