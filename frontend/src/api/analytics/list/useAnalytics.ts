"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import type { AnalyticsPage } from "@/api/analytics/types";
import { getAnalytics } from "./getAnalytics";

export function useAnalytics(page: number, firstPage: AnalyticsPage) {
  return useQuery({
    queryKey: ["analytics", page],
    queryFn: () => getAnalytics(page),
    initialData: page === 0 ? firstPage : undefined,
    placeholderData: keepPreviousData,
  });
}
