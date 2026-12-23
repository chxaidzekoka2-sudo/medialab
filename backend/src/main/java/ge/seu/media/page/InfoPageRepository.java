package ge.seu.media.page;

import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface InfoPageRepository extends Repository<InfoPage, InfoPageId> {

	Optional<InfoPage> findByCodeAndLocale(String code, String locale);

	InfoPage save(InfoPage page);
}
