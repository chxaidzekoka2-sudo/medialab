import { apiSend } from "@/lib/api-client";

export async function deactivateMaterial(publicId: string): Promise<void> {
  await apiSend("POST", `/admin/materials/${encodeURIComponent(publicId)}/deactivate`);
}
