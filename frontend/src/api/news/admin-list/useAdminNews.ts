"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import type { AdminNewsPage } from "../types";
import { getAdminNews } from "./getAdminNews";

export function useAdminNews(page: number, firstPage: AdminNewsPage) {
  return useQuery({
    queryKey: ["admin-news", page],
    queryFn: () => getAdminNews(page),
    initialData: page === 0 ? firstPage : undefined,
    placeholderData: keepPreviousData,
  });
}
