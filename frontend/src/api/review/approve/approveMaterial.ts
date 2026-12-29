import { apiSend } from "@/lib/api-client";
import type { DecisionInput } from "../types";

export async function approveMaterial({ publicId, kind }: DecisionInput): Promise<void> {
  await apiSend("POST", `/review/materials/${encodeURIComponent(publicId)}/approve?kind=${kind}`);
}
