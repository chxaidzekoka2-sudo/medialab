package ge.seu.media.material;

import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface SectionRepository extends Repository<Section, SectionCode> {

	Optional<Section> findById(SectionCode code);
}
