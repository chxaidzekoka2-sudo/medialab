import { apiGet } from "@/lib/api-client";
import { healthSchema, type Health } from "../types";

export function getHealth(): Promise<Health> {
  return apiGet("/health", healthSchema);
}
