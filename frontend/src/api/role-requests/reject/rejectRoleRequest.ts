import { apiSend } from "@/lib/api-client";

export async function rejectRoleRequest(id: number): Promise<void> {
  await apiSend("POST", `/admin/role-requests/${id}/reject`);
}
