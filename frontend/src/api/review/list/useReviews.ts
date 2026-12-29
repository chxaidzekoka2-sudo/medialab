"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import type { ReviewPage } from "../types";
import { getReviews } from "./getReviews";

export function useReviews(page: number, firstPage: ReviewPage) {
  return useQuery({
    queryKey: ["review", page],
    queryFn: () => getReviews(page),
    initialData: page === 0 ? firstPage : undefined,
    placeholderData: keepPreviousData,
  });
}
