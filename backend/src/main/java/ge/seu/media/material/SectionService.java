package ge.seu.media.material;

import ge.seu.media.error.NotFoundException;
import ge.seu.media.material.dto.SectionInfoResponse;
import ge.seu.media.material.dto.SectionRequest;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SectionService {

	private final SectionRepository sections;

	public SectionService(SectionRepository sections) {
		this.sections = sections;
	}

	@Transactional(readOnly = true)
	public List<SectionInfoResponse> list() {
		return sections.findAllByOrderByPositionAscCodeAsc().stream().map(SectionService::toResponse).toList();
	}

	@Transactional
	public SectionInfoResponse edit(SectionCode code, SectionRequest request) {
		var section = sections.findById(code).orElseThrow(NotFoundException::new);
		section.edit(request.brand().strip(), request.nameGe().strip(), request.position(),
				request.logoUrl().isBlank() ? null : request.logoUrl());
		return toResponse(section);
	}

	private static SectionInfoResponse toResponse(Section s) {
		return new SectionInfoResponse(s.getCode(), s.getBrand(), s.getNameGe(), s.getPosition(), s.getLogoUrl());
	}
}
