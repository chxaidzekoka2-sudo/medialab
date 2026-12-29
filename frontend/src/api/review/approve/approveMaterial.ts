import { apiSend } from "@/lib/api-client";

export async function approveMaterial(publicId: string): Promise<void> {
  await apiSend("POST", `/review/materials/${encodeURIComponent(publicId)}/approve`);
}
