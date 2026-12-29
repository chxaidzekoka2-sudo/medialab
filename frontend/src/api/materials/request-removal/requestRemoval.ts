import { apiSend } from "@/lib/api-client";
import type { RemovalInput } from "../types";

export async function requestRemoval({ publicId, kind }: RemovalInput): Promise<void> {
  await apiSend("POST", `/my/materials/${encodeURIComponent(publicId)}/removal`, { kind });
}
