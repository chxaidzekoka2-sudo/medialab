import { apiGet } from "@/lib/api-client";
import { documentsSchema, type SiteDocument } from "../types";

export function getDocuments(): Promise<SiteDocument[]> {
  return apiGet("/documents", documentsSchema);
}
