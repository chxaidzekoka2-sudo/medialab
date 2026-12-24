"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import type { AdminMaterialPage } from "@/api/materials/types";
import { getMyMaterials } from "./getMyMaterials";

export function useMyMaterials(page: number, firstPage: AdminMaterialPage) {
  return useQuery({
    queryKey: ["my-materials", page],
    queryFn: () => getMyMaterials(page),
    initialData: page === 0 ? firstPage : undefined,
    placeholderData: keepPreviousData,
  });
}
