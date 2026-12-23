import { cache } from "react";
import { apiErrors, apiGet } from "@/lib/api-client";
import { newsDetailSchema, type NewsDetail } from "../types";

// null ნიშნავს, რომ ასეთი გამოქვეყნებული სიახლე არ არის.
export const getNewsItem = cache(async (publicId: string): Promise<NewsDetail | null> => {
  try {
    return await apiGet(`/news/${encodeURIComponent(publicId)}`, newsDetailSchema);
  } catch (error) {
    if (error instanceof Error && error.message === apiErrors.notFound) return null;
    throw error;
  }
});
