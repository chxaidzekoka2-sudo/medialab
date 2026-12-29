"use client";

import { useQuery } from "@tanstack/react-query";
import type { SiteDocument } from "../types";
import { getDocuments } from "./getDocuments";

export function useDocuments(initial: SiteDocument[]) {
  return useQuery({ queryKey: ["documents"], queryFn: getDocuments, initialData: initial });
}
