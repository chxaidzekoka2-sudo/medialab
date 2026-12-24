import { apiSend } from "@/lib/api-client";

export async function restoreUser(id: number): Promise<void> {
  await apiSend("POST", `/admin/users/${id}/restore`);
}
