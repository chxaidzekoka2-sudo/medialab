import { apiGet } from "@/lib/api-client";
import { analyticsPageSchema, type AnalyticsPage } from "@/api/analytics/types";

export function getAnalytics(page = 0): Promise<AnalyticsPage> {
  return apiGet(`/admin/analytics?page=${page}`, analyticsPageSchema);
}
