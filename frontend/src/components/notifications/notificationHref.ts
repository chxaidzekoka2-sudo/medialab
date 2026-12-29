import type { Notification } from "@/api/notifications/types";

// გვერდი, სადაც შეტყობინების საქმე კეთდება ან ჩანს.
export function notificationHref({ kind, materialPublicId }: Notification) {
  switch (kind) {
    case "MATERIAL_SUBMITTED":
      return `/panel/review/${materialPublicId}`;
    case "MATERIAL_APPROVED":
    case "MATERIAL_RETURNED":
    case "MATERIAL_REJECTED":
      return `/panel/${materialPublicId}`;
    case "ROLE_REQUESTED":
      return "/admin/requests";
    case "ROLE_APPROVED":
    case "ROLE_REJECTED":
      return "/account";
  }
}
