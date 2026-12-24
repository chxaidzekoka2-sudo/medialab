package ge.seu.media.document;

import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface SiteDocumentRepository extends Repository<SiteDocument, DocumentCode> {

	List<SiteDocument> findAllByOrderByCode();

	Optional<SiteDocument> findById(DocumentCode code);

	SiteDocument save(SiteDocument document);

	void delete(SiteDocument document);
}
