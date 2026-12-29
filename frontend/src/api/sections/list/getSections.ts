import { z } from "zod";
import { apiGet } from "@/lib/api-client";
import { siteSectionSchema, type SiteSection } from "../types";

export function getSections(): Promise<SiteSection[]> {
  return apiGet("/sections", z.array(siteSectionSchema));
}
