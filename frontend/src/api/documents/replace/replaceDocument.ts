import { apiSend } from "@/lib/api-client";
import type { DocumentCode } from "../types";

export async function replaceDocument(code: DocumentCode, url: string): Promise<void> {
  await apiSend("PUT", `/admin/documents/${code}`, { url });
}
