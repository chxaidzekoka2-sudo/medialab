"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import type { HistoryPage } from "@/api/history/types";
import { getHistory } from "./getHistory";

export function useHistory(page: number, firstPage: HistoryPage) {
  return useQuery({
    queryKey: ["history", page],
    queryFn: () => getHistory(page),
    initialData: page === 0 ? firstPage : undefined,
    placeholderData: keepPreviousData,
  });
}
