import { apiErrors, apiGet } from "@/lib/api-client";
import { infoPageSchema, type InfoPage, type InfoPageCode } from "../types";

// null ნიშნავს, რომ ტექსტი ჯერ არ ჩაწერილა.
export async function getInfoPage(code: InfoPageCode, locale: string): Promise<InfoPage | null> {
  try {
    return await apiGet(`/pages/${code}?locale=${encodeURIComponent(locale)}`, infoPageSchema);
  } catch (error) {
    if (error instanceof Error && error.message === apiErrors.notFound) return null;
    throw error;
  }
}
