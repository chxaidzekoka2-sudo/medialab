import { apiSend } from "@/lib/api-client";
import type { MaterialInput } from "@/api/materials/types";

export async function updateMyMaterial(publicId: string, input: MaterialInput): Promise<void> {
  await apiSend("PUT", `/panel/materials/${encodeURIComponent(publicId)}`, input);
}
