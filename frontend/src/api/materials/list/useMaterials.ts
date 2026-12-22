"use client";

import { useInfiniteQuery } from "@tanstack/react-query";
import type { MaterialPage } from "../types";
import { getMaterials } from "./getMaterials";

export function useMaterials(firstPage: MaterialPage) {
  return useInfiniteQuery({
    queryKey: ["materials"],
    queryFn: ({ pageParam }) => getMaterials(pageParam),
    initialPageParam: 0,
    initialData: { pages: [firstPage], pageParams: [0] },
    getNextPageParam: (last) => (last.page + 1 < last.totalPages ? last.page + 1 : undefined),
  });
}
