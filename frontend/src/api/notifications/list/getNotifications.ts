import { apiGet } from "@/lib/api-client";
import { notificationPageSchema, type NotificationPage } from "@/api/notifications/types";

export function getNotifications(page = 0): Promise<NotificationPage> {
  return apiGet(`/panel/notifications?page=${page}`, notificationPageSchema);
}
