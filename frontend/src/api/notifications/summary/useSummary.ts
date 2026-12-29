"use client";

import { useQuery } from "@tanstack/react-query";
import type { Summary } from "../types";
import { getSummary } from "./getSummary";

// რაოდენობა წუთში ერთხელ თავისით ახლდება.
export function useSummary(initial: Summary) {
  return useQuery({
    queryKey: ["summary"],
    queryFn: getSummary,
    initialData: initial,
    staleTime: 0,
    refetchInterval: 60_000,
  });
}
