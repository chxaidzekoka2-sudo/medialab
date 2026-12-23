import { apiSend } from "@/lib/api-client";
import type { NewsInput } from "../types";

export async function updateNews(publicId: string, input: NewsInput): Promise<void> {
  await apiSend("PUT", `/admin/news/${encodeURIComponent(publicId)}`, input);
}
