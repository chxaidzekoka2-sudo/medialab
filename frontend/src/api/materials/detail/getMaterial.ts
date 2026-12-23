import { cache } from "react";
import { apiErrors, apiGet } from "@/lib/api-client";
import { materialDetailSchema, type MaterialDetail } from "../types";

// null ნიშნავს, რომ ასეთი გამოქვეყნებული მასალა არ არის.
// cache: ერთი მოთხოვნისას გვერდი და მისი სათაური ბექს ერთხელ ეკითხება.
export const getMaterial = cache(async (publicId: string): Promise<MaterialDetail | null> => {
  try {
    return await apiGet(`/materials/${encodeURIComponent(publicId)}`, materialDetailSchema);
  } catch (error) {
    if (error instanceof Error && error.message === apiErrors.notFound) return null;
    throw error;
  }
});
