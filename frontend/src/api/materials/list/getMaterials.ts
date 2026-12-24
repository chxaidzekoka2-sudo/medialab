import { apiGet } from "@/lib/api-client";
import { materialPageSchema, type MaterialPage, type MaterialsParams } from "../types";

// 5 ზედა ბლოკში და 6 ბადეში (PUB-001).
export const HOME_PAGE_SIZE = 11;

export function getMaterials(params: MaterialsParams, page = 0): Promise<MaterialPage> {
  const query = new URLSearchParams({ page: String(page), size: String(params.size) });
  if (params.section) query.set("section", params.section);
  if (params.year) query.set("year", String(params.year));
  if (params.semester) query.set("semester", params.semester);
  if (params.author) query.set("author", params.author);
  if (params.home) query.set("home", "true");
  if (params.profile) query.set("profile", params.profile);
  return apiGet(`/materials?${query}`, materialPageSchema);
}
