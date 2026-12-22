import { apiGet } from "@/lib/api-client";
import { yearsSchema, type SectionCode } from "../types";

export function getYears(section: SectionCode): Promise<number[]> {
  return apiGet(`/materials/years?section=${section}`, yearsSchema);
}
