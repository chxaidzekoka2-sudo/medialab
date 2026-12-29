package ge.seu.media.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository extends JpaRepository<AuditEntry, Long> {

	@Override
	@EntityGraph(attributePaths = { "actor", "user" })
	Page<AuditEntry> findAll(Pageable pageable);
}
