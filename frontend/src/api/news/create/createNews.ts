import { apiSend } from "@/lib/api-client";
import type { NewsInput } from "../types";

export async function createNews(input: NewsInput): Promise<void> {
  await apiSend("POST", "/admin/news", input);
}
