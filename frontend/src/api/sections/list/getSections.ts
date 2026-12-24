import { apiGet } from "@/lib/api-client";
import { sectionsSchema, type SectionInfo } from "../types";

// რიგით დალაგებული (position).
export function getSections(): Promise<SectionInfo[]> {
  return apiGet("/sections", sectionsSchema);
}
