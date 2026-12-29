import { apiGet } from "@/lib/api-client";
import { analyticsPageSchema, type AnalyticsPage } from "../types";

export function getAnalytics(page = 0): Promise<AnalyticsPage> {
  return apiGet(`/admin/analytics?page=${page}`, analyticsPageSchema);
}
