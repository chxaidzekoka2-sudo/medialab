import { apiSend } from "@/lib/api-client";

export async function approveMaterial(publicId: string): Promise<void> {
  await apiSend("POST", `/panel/review/${encodeURIComponent(publicId)}/approve`);
}
