import { apiSend } from "@/lib/api-client";
import type { MaterialInput } from "../types";

export async function updateMaterial(publicId: string, input: MaterialInput): Promise<void> {
  await apiSend("PUT", `/admin/materials/${encodeURIComponent(publicId)}`, input);
}
