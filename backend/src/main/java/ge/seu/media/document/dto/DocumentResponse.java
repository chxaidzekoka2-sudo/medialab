package ge.seu.media.document.dto;

import ge.seu.media.document.DocumentCode;
import java.time.Instant;

public record DocumentResponse(DocumentCode code, String url, Instant updatedAt) {
}
