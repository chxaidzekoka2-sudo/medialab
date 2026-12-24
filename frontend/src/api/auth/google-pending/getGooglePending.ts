import { apiErrors, apiGet } from "@/lib/api-client";
import { googlePendingSchema, type GooglePending } from "../types";

// null: სესიაში Google-ის დაუსრულებელი რეგისტრაცია არ არის (ან ვადა გაუვიდა).
export async function getGooglePending(): Promise<GooglePending | null> {
  try {
    return await apiGet("/auth/google/pending", googlePendingSchema);
  } catch (error) {
    if (error instanceof Error && error.message === apiErrors.notFound) return null;
    throw error;
  }
}
