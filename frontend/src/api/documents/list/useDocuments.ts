"use client";

import { useQuery } from "@tanstack/react-query";
import { documentKeys, type SiteDocument } from "../types";
import { getDocuments } from "./getDocuments";

export function useDocuments(initialData: SiteDocument[]) {
  return useQuery({ queryKey: documentKeys.all, queryFn: getDocuments, initialData });
}
