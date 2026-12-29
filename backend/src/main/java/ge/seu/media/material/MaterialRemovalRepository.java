package ge.seu.media.material;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.Repository;

interface MaterialRemovalRepository extends Repository<MaterialRemoval, Long> {

	Optional<MaterialRemoval> findByMaterial(Material material);

	List<MaterialRemoval> findByMaterialIn(Collection<Material> materials);

	MaterialRemoval save(MaterialRemoval removal);

	void delete(MaterialRemoval removal);
}
