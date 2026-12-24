import { apiSend } from "@/lib/api-client";

export async function rejectMaterial({ publicId, comment }: { publicId: string; comment: string }): Promise<void> {
  await apiSend("POST", `/panel/review/${encodeURIComponent(publicId)}/reject`, { comment });
}
