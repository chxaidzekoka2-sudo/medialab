import { apiErrors, apiUpload } from "@/lib/api-client";
import { fileKinds, uploadSchema, type FileKind } from "../types";

export async function uploadFile(file: File, kind: FileKind): Promise<string> {
  if (file.size > fileKinds[kind].megabytes * 1024 * 1024) throw new Error(apiErrors.tooLarge);
  const form = new FormData();
  form.set("file", file);
  form.set("kind", kind);
  return (await apiUpload("/admin/files", form, uploadSchema)).url;
}
