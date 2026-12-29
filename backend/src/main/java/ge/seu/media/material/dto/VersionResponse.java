package ge.seu.media.material.dto;

import ge.seu.media.material.MaterialVersion;
import java.util.List;

// changed: რომელი ველები განსხვავდება მასალის ახლანდელი შინაარსისგან.
public record VersionResponse(VersionRow version, MaterialDetailResponse detail, List<String> changed,
		List<FormAuthorResponse> authors) {

	public static VersionResponse of(MaterialVersion version) {
		return new VersionResponse(VersionRow.of(version), MaterialDetailResponse.of(version.getMaterial(), version),
				version.changedFrom(version.getMaterial()), FormAuthorResponse.of(version));
	}
}
