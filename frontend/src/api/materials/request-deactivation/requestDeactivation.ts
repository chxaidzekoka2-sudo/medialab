import { apiSend } from "@/lib/api-client";

export async function requestDeactivation(publicId: string): Promise<void> {
  await apiSend("POST", `/panel/materials/${encodeURIComponent(publicId)}/request-deactivation`);
}
