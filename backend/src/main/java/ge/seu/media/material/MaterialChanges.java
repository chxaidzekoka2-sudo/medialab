package ge.seu.media.material;

import ge.seu.media.material.dto.AdminMaterialPageResponse;
import ge.seu.media.material.dto.AdminMaterialResponse;
import ge.seu.media.material.dto.AdminMaterialRow;
import ge.seu.media.material.dto.ChangeResponse;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

// პანელის პასუხები: მასალა თავისი შესწორებითა და მოთხოვნით.
@Component
class MaterialChanges {

	private final MaterialEditRepository edits;
	private final MaterialRemovalRepository removals;

	MaterialChanges(MaterialEditRepository edits, MaterialRemovalRepository removals) {
		this.edits = edits;
		this.removals = removals;
	}

	AdminMaterialPageResponse page(Page<Material> page) {
		var pageEdits = edits.findByMaterialIn(page.getContent()).stream()
				.collect(Collectors.toMap(MaterialEdit::getMaterial, Function.identity()));
		var pageRemovals = removals.findByMaterialIn(page.getContent()).stream()
				.collect(Collectors.toMap(MaterialRemoval::getMaterial, Function.identity()));
		return new AdminMaterialPageResponse(
				page.map(m -> AdminMaterialRow.of(m, ChangeResponse.of(pageEdits.get(m), pageRemovals.get(m))))
						.getContent(),
				page.getNumber(), page.getTotalPages());
	}

	// ადმინის ფორმა: რაც საიტზე ჩანს.
	AdminMaterialResponse published(Material material) {
		return AdminMaterialResponse.of(material, material, change(material));
	}

	// დამმატებლის ფორმა: დაწყებული შესწორება, თუ არის. უარყოფილის შემდეგ ისევ საიტის ვერსია.
	AdminMaterialResponse working(Material material) {
		var content = edits.findByMaterial(material).filter(edit -> edit.getStatus() != MaterialStatus.REJECTED)
				.<MaterialContent>map(Function.identity()).orElse(material);
		return AdminMaterialResponse.of(material, content, change(material));
	}

	private ChangeResponse change(Material material) {
		return ChangeResponse.of(edits.findByMaterial(material).orElse(null),
				removals.findByMaterial(material).orElse(null));
	}
}
