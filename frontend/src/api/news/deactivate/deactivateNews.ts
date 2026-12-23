import { apiSend } from "@/lib/api-client";

export async function deactivateNews(publicId: string): Promise<void> {
  await apiSend("POST", `/admin/news/${encodeURIComponent(publicId)}/deactivate`);
}
