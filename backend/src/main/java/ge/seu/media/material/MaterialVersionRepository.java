package ge.seu.media.material;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;

interface MaterialVersionRepository extends Repository<MaterialVersion, Long> {

	@EntityGraph(attributePaths = "replacedBy")
	Page<MaterialVersion> findByMaterialPublicId(String publicId, Pageable pageable);

	Optional<MaterialVersion> findByMaterialPublicIdAndNumber(String publicId, int number);

	int countByMaterial(Material material);

	void deleteByMaterial(Material material);

	MaterialVersion save(MaterialVersion version);
}
