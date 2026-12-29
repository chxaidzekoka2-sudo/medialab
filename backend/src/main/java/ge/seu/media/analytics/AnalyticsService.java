package ge.seu.media.analytics;

import ge.seu.media.analytics.dto.AnalyticsPageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalyticsService {

	private final AnalyticsRepository analytics;

	public AnalyticsService(AnalyticsRepository analytics) {
		this.analytics = analytics;
	}

	// გვარების მიხედვით; სხვა დალაგება არ მიიღება.
	@Transactional(readOnly = true)
	public AnalyticsPageResponse list(Pageable pageable) {
		var page = analytics.findUploaders(PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()));
		return new AnalyticsPageResponse(page.getContent(), page.getNumber(), page.getTotalPages());
	}
}
