package ge.seu.media.document;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface DocumentRepository extends Repository<Document, Long> {

	// თითო სახის ბოლო ვერსია.
	@Query("select d from Document d where d.id in (select max(x.id) from Document x group by x.kind)")
	List<Document> findCurrent();

	Document save(Document document);
}
