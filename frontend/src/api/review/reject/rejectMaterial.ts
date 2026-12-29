import { apiSend } from "@/lib/api-client";
import type { RefusalInput } from "../types";

export async function rejectMaterial({ publicId, comment }: RefusalInput): Promise<void> {
  await apiSend("POST", `/review/materials/${encodeURIComponent(publicId)}/reject`, { comment });
}
