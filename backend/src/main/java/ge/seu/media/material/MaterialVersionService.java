package ge.seu.media.material;

import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.dto.VersionPageResponse;
import ge.seu.media.material.dto.VersionResponse;
import ge.seu.media.material.dto.VersionRow;
import ge.seu.media.user.UserRepository;
import java.time.Instant;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

// გამოქვეყნებული მასალის წინა ვერსიები.
@Service
public class MaterialVersionService {

	private final MaterialVersionRepository versions;
	private final MaterialRepository materials;
	private final UserRepository users;

	public MaterialVersionService(MaterialVersionRepository versions, MaterialRepository materials,
			UserRepository users) {
		this.versions = versions;
		this.materials = materials;
		this.users = users;
	}

	// ცვლის მასალას და ძველ შინაარსს ინახავს, თუ მასალა ოდესმე გამოქვეყნდა და მართლა შეიცვალა.
	// გამომძახებელს მასალა ჩაკეტილი აქვს, ამიტომ ნომერი არ მეორდება.
	@Transactional(propagation = Propagation.MANDATORY)
	public void replace(Material material, long userId, Runnable change) {
		var old = new MaterialVersion(material);
		change.run();
		if (material.getPublishedAt() == null || material.changedFrom(old).isEmpty()) {
			return;
		}
		old.replaced(versions.countByMaterial(material) + 1, users.getReferenceById(userId), Instant.now());
		versions.save(old);
	}

	// ბოლო პირველია.
	@Transactional(readOnly = true)
	public VersionPageResponse list(String publicId, Pageable pageable) {
		if (materials.findByPublicId(publicId).isEmpty()) {
			throw new NotFoundException();
		}
		var page = versions.findByMaterialPublicId(publicId, PageRequest.of(pageable.getPageNumber(),
				pageable.getPageSize(), Sort.by("number").descending()));
		return new VersionPageResponse(page.map(VersionRow::of).getContent(), page.getNumber(), page.getTotalPages());
	}

	@Transactional(readOnly = true)
	public VersionResponse one(String publicId, int number) {
		return versions.findByMaterialPublicIdAndNumber(publicId, number).map(VersionResponse::of)
				.orElseThrow(NotFoundException::new);
	}
}
