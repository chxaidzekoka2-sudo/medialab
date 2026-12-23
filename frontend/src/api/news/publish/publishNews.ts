import { apiSend } from "@/lib/api-client";

export async function publishNews(publicId: string): Promise<void> {
  await apiSend("POST", `/admin/news/${encodeURIComponent(publicId)}/publish`);
}
