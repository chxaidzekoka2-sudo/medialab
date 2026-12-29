package ge.seu.media.material.dto;

import ge.seu.media.material.Section;
import ge.seu.media.material.SectionCode;

// logoUrl null-ია, სანამ ლოგო არ არის ატვირთული.
public record SiteSectionResponse(SectionCode code, String brand, String nameGe, String logoUrl) {

	public static SiteSectionResponse of(Section section) {
		return new SiteSectionResponse(section.getCode(), section.getBrand(), section.getNameGe(), section.getLogoUrl());
	}
}
