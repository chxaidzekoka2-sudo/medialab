"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import type { AdminMaterialPage } from "../types";
import { getAdminMaterials } from "./getAdminMaterials";

export function useAdminMaterials(page: number, firstPage: AdminMaterialPage) {
  return useQuery({
    queryKey: ["admin-materials", page],
    queryFn: () => getAdminMaterials(page),
    initialData: page === 0 ? firstPage : undefined,
    placeholderData: keepPreviousData,
  });
}
