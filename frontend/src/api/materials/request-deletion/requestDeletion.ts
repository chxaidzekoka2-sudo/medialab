import { apiSend } from "@/lib/api-client";

export async function requestDeletion(publicId: string): Promise<void> {
  await apiSend("POST", `/panel/materials/${encodeURIComponent(publicId)}/request-deletion`);
}
