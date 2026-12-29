package ge.seu.media.material;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.Repository;

interface MaterialEditRepository extends Repository<MaterialEdit, Long> {

	Optional<MaterialEdit> findByMaterial(Material material);

	List<MaterialEdit> findByMaterialIn(Collection<Material> materials);

	MaterialEdit save(MaterialEdit edit);

	void delete(MaterialEdit edit);
}
