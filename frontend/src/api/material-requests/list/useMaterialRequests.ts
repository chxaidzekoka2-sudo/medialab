"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import type { QueuePage } from "@/api/materials/types";
import { getMaterialRequests } from "./getMaterialRequests";

export function useMaterialRequests(page: number, firstPage: QueuePage) {
  return useQuery({
    queryKey: ["material-requests", page],
    queryFn: () => getMaterialRequests(page),
    initialData: page === 0 ? firstPage : undefined,
    placeholderData: keepPreviousData,
  });
}
