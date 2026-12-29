import { apiGet } from "@/lib/api-client";
import { reviewPageSchema, type ReviewPage } from "../types";

export function getReviews(page = 0): Promise<ReviewPage> {
  return apiGet(`/review/materials?page=${page}`, reviewPageSchema);
}
