import { apiErrors, apiUpload } from "@/lib/api-client";
import { documentMegabytes, documentSchema, type DocumentKind } from "../types";

export async function uploadDocument(file: File, kind: DocumentKind): Promise<void> {
  if (file.size > documentMegabytes * 1024 * 1024) throw new Error(apiErrors.tooLarge);
  const form = new FormData();
  form.set("file", file);
  form.set("kind", kind);
  await apiUpload("/admin/documents", form, documentSchema);
}
