import { apiGet } from "@/lib/api-client";
import { notificationPageSchema, type NotificationPage } from "../types";

export function getNotifications(page = 0): Promise<NotificationPage> {
  return apiGet(`/notifications?page=${page}`, notificationPageSchema);
}
