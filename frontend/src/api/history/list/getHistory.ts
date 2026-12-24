import { apiGet } from "@/lib/api-client";
import { historyPageSchema, type HistoryPage } from "@/api/history/types";

export function getHistory(page = 0): Promise<HistoryPage> {
  return apiGet(`/admin/history?page=${page}`, historyPageSchema);
}
