package ge.seu.media.material.dto;

import java.time.Instant;

// დასადასტურებელი: kind = PUBLISH (გაგზავნილი მასალა), EDIT, DEACTIVATE ან DELETE.
public record QueueRow(String publicId, String title, String sectionBrand, String ownerName, String kind,
		Instant since) {
}
