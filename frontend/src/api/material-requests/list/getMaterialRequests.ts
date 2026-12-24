import { apiGet } from "@/lib/api-client";
import { queuePageSchema, type QueuePage } from "@/api/materials/types";

export function getMaterialRequests(page = 0): Promise<QueuePage> {
  return apiGet(`/admin/material-requests?page=${page}`, queuePageSchema);
}
