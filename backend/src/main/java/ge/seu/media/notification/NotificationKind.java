package ge.seu.media.notification;

public enum NotificationKind {
	MATERIAL_SUBMITTED, MATERIAL_APPROVED, MATERIAL_RETURNED, MATERIAL_REJECTED,
	EDIT_SUBMITTED, EDIT_APPROVED, EDIT_RETURNED, EDIT_REJECTED,
	DEACTIVATE_REQUESTED, DEACTIVATE_APPROVED, DEACTIVATE_RETURNED,
	DELETE_REQUESTED, DELETE_APPROVED, DELETE_RETURNED,
	ROLE_REQUESTED, ROLE_APPROVED, ROLE_REJECTED;

	// გადამწყვეტისთვისაა: სხვის მოთხოვნას ეხება.
	boolean isForDecider() {
		return this == MATERIAL_SUBMITTED || this == EDIT_SUBMITTED || isForAdmin();
	}

	// რედაქტორი ამას ვერ წყვეტს.
	boolean isForAdmin() {
		return this == DEACTIVATE_REQUESTED || this == DELETE_REQUESTED || this == ROLE_REQUESTED;
	}
}
