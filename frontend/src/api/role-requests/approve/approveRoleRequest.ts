import { apiSend } from "@/lib/api-client";

export async function approveRoleRequest(id: number): Promise<void> {
  await apiSend("POST", `/admin/role-requests/${id}/approve`);
}
