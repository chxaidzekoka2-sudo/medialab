"use client";

import { useSummary } from "@/api/notifications/summary";
import type { Summary } from "@/api/notifications/types";

// რაოდენობა სახელის გვერდით: „მოთხოვნები (2)“. ნული არ იწერება.
export function SummaryCount({ of, initial }: { of: keyof Summary; initial: Summary }) {
  const { data } = useSummary(initial);
  return data[of] > 0 && ` (${data[of]})`;
}
