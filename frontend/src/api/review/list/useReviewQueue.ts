"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import type { QueuePage } from "@/api/materials/types";
import { getReviewQueue } from "./getReviewQueue";

export function useReviewQueue(page: number, firstPage: QueuePage) {
  return useQuery({
    queryKey: ["review", page],
    queryFn: () => getReviewQueue(page),
    initialData: page === 0 ? firstPage : undefined,
    placeholderData: keepPreviousData,
  });
}
