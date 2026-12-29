import { apiSend } from "@/lib/api-client";

// confirm: ადმინმა კითხვას უკვე უპასუხა.
export async function deleteNews(publicId: string): Promise<void> {
  await apiSend("DELETE", `/admin/news/${encodeURIComponent(publicId)}?confirm=true`);
}
