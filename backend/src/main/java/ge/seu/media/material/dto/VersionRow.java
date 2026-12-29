package ge.seu.media.material.dto;

import ge.seu.media.material.MaterialVersion;
import java.time.Instant;

public record VersionRow(int number, String title, Instant replacedAt, String replacedByName) {

	public static VersionRow of(MaterialVersion version) {
		return new VersionRow(version.getNumber(), version.getTitle(), version.getReplacedAt(),
				version.getReplacedByName());
	}
}
