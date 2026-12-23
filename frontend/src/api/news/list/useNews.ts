"use client";

import { useInfiniteQuery } from "@tanstack/react-query";
import type { NewsPage, NewsParams } from "../types";
import { getNews } from "./getNews";

export function useNews(params: NewsParams, firstPage: NewsPage) {
  return useInfiniteQuery({
    queryKey: ["news", params],
    queryFn: ({ pageParam }) => getNews(params, pageParam),
    initialPageParam: 0,
    initialData: { pages: [firstPage], pageParams: [0] },
    getNextPageParam: (last) => (last.page + 1 < last.totalPages ? last.page + 1 : undefined),
  });
}
