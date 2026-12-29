import { apiErrors, apiGet } from "@/lib/api-client";
import { reviewSchema, type Review } from "../types";

// null ნიშნავს, რომ მასალა განსახილველი აღარ არის ან საკუთარია.
export async function getReview(publicId: string): Promise<Review | null> {
  try {
    return await apiGet(`/review/materials/${encodeURIComponent(publicId)}`, reviewSchema);
  } catch (error) {
    if (error instanceof Error && error.message === apiErrors.notFound) return null;
    throw error;
  }
}
