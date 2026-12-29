import { z } from "zod";
import { apiGet } from "@/lib/api-client";
import { documentSchema, type SiteDocument } from "../types";

export function getDocuments(): Promise<SiteDocument[]> {
  return apiGet("/documents", z.array(documentSchema));
}
