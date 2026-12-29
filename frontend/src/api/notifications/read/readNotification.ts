import { apiSend } from "@/lib/api-client";

export async function readNotification(id: number): Promise<void> {
  await apiSend("POST", `/notifications/${id}/read`);
}
