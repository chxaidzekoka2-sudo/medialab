import { apiGet } from "@/lib/api-client";
import { summarySchema, type Summary } from "../types";

export function getSummary(): Promise<Summary> {
  return apiGet("/notifications/summary", summarySchema);
}
