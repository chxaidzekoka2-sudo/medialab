import { apiSend } from "@/lib/api-client";

export async function declineMaterialRequest({ publicId, comment }: { publicId: string; comment: string }): Promise<void> {
  await apiSend("POST", `/admin/material-requests/${encodeURIComponent(publicId)}/decline`, { comment });
}
