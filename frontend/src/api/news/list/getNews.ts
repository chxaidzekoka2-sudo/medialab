import { apiGet } from "@/lib/api-client";
import { newsPageSchema, type NewsPage, type NewsParams } from "../types";

export function getNews(params: NewsParams, page = 0): Promise<NewsPage> {
  const query = new URLSearchParams({ page: String(page), size: "12" });
  if (params.year) query.set("year", String(params.year));
  if (params.semester) query.set("semester", params.semester);
  return apiGet(`/news?${query}`, newsPageSchema);
}
