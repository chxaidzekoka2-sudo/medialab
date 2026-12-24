package ge.seu.media.material.dto;

import ge.seu.media.material.MaterialStatus;
import ge.seu.media.material.RequestKind;
import java.time.Instant;

public record AdminMaterialRow(String publicId, String title, String sectionBrand, MaterialStatus status,
		Instant publishedAt, String ownerName, RequestKind requestKind, String decisionComment) {
}
