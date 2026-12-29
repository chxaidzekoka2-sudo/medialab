import { apiSend } from "@/lib/api-client";
import type { RefusalInput } from "../types";

export async function rejectMaterial({ publicId, kind, comment }: RefusalInput): Promise<void> {
  await apiSend("POST", `/review/materials/${encodeURIComponent(publicId)}/reject?kind=${kind}`, { comment });
}
