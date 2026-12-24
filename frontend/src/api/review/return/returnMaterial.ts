import { apiSend } from "@/lib/api-client";

export async function returnMaterial({ publicId, comment }: { publicId: string; comment: string }): Promise<void> {
  await apiSend("POST", `/panel/review/${encodeURIComponent(publicId)}/return`, { comment });
}
