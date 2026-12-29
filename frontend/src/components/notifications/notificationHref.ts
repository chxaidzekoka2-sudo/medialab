import type { Notification } from "@/api/notifications/types";

// გვერდი, სადაც შეტყობინების საქმე კეთდება ან ჩანს.
export function notificationHref({ kind, materialPublicId }: Notification) {
  switch (kind) {
    case "MATERIAL_SUBMITTED":
    case "EDIT_SUBMITTED":
    case "DEACTIVATE_REQUESTED":
    case "DELETE_REQUESTED":
      return `/panel/review/${materialPublicId}`;
    case "MATERIAL_APPROVED":
    case "MATERIAL_RETURNED":
    case "MATERIAL_REJECTED":
    case "EDIT_APPROVED":
    case "EDIT_RETURNED":
    case "EDIT_REJECTED":
    case "DEACTIVATE_APPROVED":
    case "DEACTIVATE_RETURNED":
    case "DELETE_RETURNED":
      return `/panel/${materialPublicId}`;
    // მასალა აღარ არსებობს.
    case "DELETE_APPROVED":
      return "/panel";
    case "ROLE_REQUESTED":
      return "/admin/requests";
    case "ROLE_APPROVED":
    case "ROLE_REJECTED":
      return "/account";
  }
}
