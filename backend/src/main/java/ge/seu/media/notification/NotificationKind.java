package ge.seu.media.notification;

public enum NotificationKind {
	MATERIAL_SUBMITTED, MATERIAL_APPROVED, MATERIAL_RETURNED, MATERIAL_REJECTED,
	ROLE_REQUESTED, ROLE_APPROVED, ROLE_REJECTED;

	// გადამწყვეტისთვისაა: სხვის მოთხოვნას ეხება.
	boolean isForDecider() {
		return this == MATERIAL_SUBMITTED || this == ROLE_REQUESTED;
	}
}
