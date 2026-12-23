package ge.seu.media.page;

import ge.seu.media.error.NotFoundException;
import ge.seu.media.page.dto.InfoPageResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InfoPageService {

	private final InfoPageRepository repository;

	public InfoPageService(InfoPageRepository repository) {
		this.repository = repository;
	}

	@Transactional(readOnly = true)
	public InfoPageResponse one(String code, String locale) {
		var page = repository.findByCodeAndLocale(code, locale).orElseThrow(NotFoundException::new);
		return new InfoPageResponse(page.getTitle(), page.getBody());
	}
}
