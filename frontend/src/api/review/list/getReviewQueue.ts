import { apiGet } from "@/lib/api-client";
import { queuePageSchema, type QueuePage } from "@/api/materials/types";

export function getReviewQueue(page = 0): Promise<QueuePage> {
  return apiGet(`/panel/review?page=${page}`, queuePageSchema);
}
