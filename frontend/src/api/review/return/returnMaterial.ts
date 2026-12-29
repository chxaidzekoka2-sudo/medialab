import { apiSend } from "@/lib/api-client";
import type { RefusalInput } from "../types";

export async function returnMaterial({ publicId, kind, comment }: RefusalInput): Promise<void> {
  await apiSend("POST", `/review/materials/${encodeURIComponent(publicId)}/return?kind=${kind}`, { comment });
}
