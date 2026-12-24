package ge.seu.media.history.dto;

import ge.seu.media.history.HistoryAction;
import java.time.Instant;

public record HistoryResponse(long id, Instant at, String actorName, HistoryAction action, String materialPublicId,
		String materialTitle, String targetName, String comment) {
}
