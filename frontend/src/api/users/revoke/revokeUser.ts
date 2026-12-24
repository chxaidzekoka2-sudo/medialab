import { apiSend } from "@/lib/api-client";

export async function revokeUser(id: number): Promise<void> {
  await apiSend("POST", `/admin/users/${id}/revoke`);
}
