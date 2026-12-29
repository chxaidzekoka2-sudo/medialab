import { apiSend } from "@/lib/api-client";

// confirm: ადმინმა კითხვას უკვე უპასუხა.
export async function deleteMaterial(publicId: string): Promise<void> {
  await apiSend("DELETE", `/admin/materials/${encodeURIComponent(publicId)}?confirm=true`);
}
