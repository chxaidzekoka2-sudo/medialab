package ge.seu.media.audit.dto;

import ge.seu.media.audit.AuditAction;
import ge.seu.media.audit.AuditEntry;
import ge.seu.media.user.Role;
import ge.seu.media.user.User;
import java.time.Instant;

// actorName null-ია, როცა მოქმედება სისტემამ შეასრულა. ივსება ან user ველები და role, ან material ველები.
public record AuditResponse(long id, Instant createdAt, String actorName, AuditAction action, String userName,
		String userEmail, Role role, String materialPublicId, String materialTitle) {

	public static AuditResponse of(AuditEntry entry) {
		var actor = entry.getActor();
		var user = entry.getUser();
		return new AuditResponse(entry.getId(), entry.getCreatedAt(), name(actor),
				entry.getAction(), name(user), user == null ? null : user.getEmail(), entry.getRole(),
				entry.getMaterialPublicId(), entry.getMaterialTitle());
	}

	private static String name(User user) {
		return user == null ? null : user.getFirstName() + " " + user.getLastName();
	}
}
