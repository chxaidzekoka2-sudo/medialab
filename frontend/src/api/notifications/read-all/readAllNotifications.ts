import { apiSend } from "@/lib/api-client";

export async function readAllNotifications(): Promise<void> {
  await apiSend("POST", "/panel/notifications/read");
}
