package ge.seu.media.material;

import ge.seu.media.error.InvalidInputException;
import ge.seu.media.material.dto.SectionRequest;
import ge.seu.media.material.dto.SectionsRequest;
import ge.seu.media.material.dto.SiteSectionResponse;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SectionService {

	private final SectionRepository sections;

	public SectionService(SectionRepository sections) {
		this.sections = sections;
	}

	@Transactional(readOnly = true)
	public List<SiteSectionResponse> list() {
		return sections.findAllByOrderByPosition().stream().map(SiteSectionResponse::of).toList();
	}

	// განყოფილება არ ემატება და არ იშლება: ხუთივე ერთად ინახება, ან არც ერთი.
	@Transactional
	public void update(SectionsRequest request) {
		var items = request.sections();
		var codes = items.stream().map(SectionRequest::code).collect(Collectors.toSet());
		// SEU Stories გამიჯნულია და ყოველთვის ბოლოა.
		if (items.size() != SectionCode.values().length || !codes.equals(Set.of(SectionCode.values()))
				|| items.getLast().code() != SectionCode.STORIES) {
			throw new InvalidInputException();
		}
		for (int i = 0; i < items.size(); i++) {
			var item = items.get(i);
			sections.findById(item.code()).orElseThrow().edit(item.brand().strip(), item.nameGe().strip(),
					item.logoUrl().isEmpty() ? null : item.logoUrl(), i + 1);
		}
	}
}
