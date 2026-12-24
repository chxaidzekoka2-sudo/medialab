import { apiSend } from "@/lib/api-client";

export async function submitMaterial(publicId: string): Promise<void> {
  await apiSend("POST", `/panel/materials/${encodeURIComponent(publicId)}/submit`);
}
