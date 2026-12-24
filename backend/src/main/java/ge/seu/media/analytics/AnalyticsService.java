package ge.seu.media.analytics;

import ge.seu.media.analytics.dto.AnalyticsPageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalyticsService {

	private final AnalyticsRepository repository;

	public AnalyticsService(AnalyticsRepository repository) {
		this.repository = repository;
	}

	// დალაგება მოთხოვნაშია (გვარით), კლიენტი მას ვერ ცვლის.
	@Transactional(readOnly = true)
	public AnalyticsPageResponse perUploader(Pageable pageable) {
		var page = repository.perUploader(PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()));
		return new AnalyticsPageResponse(page.getContent(), page.getNumber(), page.getTotalPages());
	}
}
