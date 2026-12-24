import { apiSend } from "@/lib/api-client";
import type { DocumentCode } from "../types";

export async function removeDocument(code: DocumentCode): Promise<void> {
  await apiSend("DELETE", `/admin/documents/${code}`);
}
