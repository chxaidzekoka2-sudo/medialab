import { apiSend } from "@/lib/api-client";

export async function deleteMaterial(publicId: string): Promise<void> {
  await apiSend("DELETE", `/admin/materials/${encodeURIComponent(publicId)}`);
}
