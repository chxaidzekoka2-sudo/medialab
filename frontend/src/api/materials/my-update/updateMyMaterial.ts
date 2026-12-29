import { apiSend } from "@/lib/api-client";
import type { MaterialInput } from "../types";

export async function updateMyMaterial(publicId: string, input: MaterialInput): Promise<void> {
  await apiSend("PUT", `/my/materials/${encodeURIComponent(publicId)}`, input);
}
