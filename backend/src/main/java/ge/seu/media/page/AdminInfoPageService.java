package ge.seu.media.page;

import ge.seu.media.error.NotFoundException;
import ge.seu.media.page.dto.AdminInfoPageResponse;
import ge.seu.media.page.dto.InfoPageRequest;
import ge.seu.media.page.dto.InfoPageResponse;
import ge.seu.media.page.dto.InfoTextRequest;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminInfoPageService {

	private static final Set<String> CODES = Set.of("about", "contact");

	private final InfoPageRepository repository;

	public AdminInfoPageService(InfoPageRepository repository) {
		this.repository = repository;
	}

	@Transactional(readOnly = true)
	public AdminInfoPageResponse one(String code) {
		check(code);
		return new AdminInfoPageResponse(text(code, "ge"), text(code, "en"));
	}

	// ორივე ენა ერთად ინახება: ან ორივე, ან არც ერთი.
	@Transactional
	public void update(String code, InfoPageRequest request) {
		check(code);
		save(code, "ge", request.ge());
		save(code, "en", request.en());
	}

	private void check(String code) {
		if (!CODES.contains(code)) {
			throw new NotFoundException();
		}
	}

	private InfoPageResponse text(String code, String locale) {
		return repository.findByCodeAndLocale(code, locale)
				.map(p -> new InfoPageResponse(p.getTitle(), p.getBody()))
				.orElseGet(() -> new InfoPageResponse("", ""));
	}

	private void save(String code, String locale, InfoTextRequest text) {
		var page = repository.findByCodeAndLocale(code, locale).orElseGet(() -> new InfoPage(code, locale));
		page.edit(text.title().strip(), text.body().strip());
		repository.save(page);
	}
}
