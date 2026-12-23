import { apiGet } from "@/lib/api-client";
import { newsYearsSchema } from "../types";

export function getNewsYears(): Promise<number[]> {
  return apiGet("/news/years", newsYearsSchema);
}
