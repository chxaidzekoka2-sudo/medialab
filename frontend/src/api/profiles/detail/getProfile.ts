import { apiErrors, apiGet } from "@/lib/api-client";
import { profileSchema, type Profile } from "../types";

// null ნიშნავს, რომ ასეთი პროფილი არ არსებობს.
export async function getProfile(code: string): Promise<Profile | null> {
  try {
    return await apiGet(`/profiles/${encodeURIComponent(code)}`, profileSchema);
  } catch (error) {
    if (error instanceof Error && error.message === apiErrors.notFound) return null;
    throw error;
  }
}
