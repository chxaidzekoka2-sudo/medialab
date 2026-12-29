"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import type { AuditPage } from "../types";
import { getAudit } from "./getAudit";

export function useAudit(page: number, firstPage: AuditPage) {
  return useQuery({
    queryKey: ["audit", page],
    queryFn: () => getAudit(page),
    initialData: page === 0 ? firstPage : undefined,
    placeholderData: keepPreviousData,
  });
}
