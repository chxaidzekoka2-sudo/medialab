import { apiSend } from "@/lib/api-client";

export async function approveMaterialRequest(publicId: string): Promise<void> {
  await apiSend("POST", `/admin/material-requests/${encodeURIComponent(publicId)}/approve`);
}
