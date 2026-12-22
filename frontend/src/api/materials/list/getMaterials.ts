import { apiGet } from "@/lib/api-client";
import { materialPageSchema, type MaterialPage } from "../types";

// 5 ზედა ბლოკში და 6 ბადეში (PUB-001).
export const HOME_PAGE_SIZE = 11;

export function getMaterials(page = 0, size = HOME_PAGE_SIZE): Promise<MaterialPage> {
  return apiGet(`/materials?page=${page}&size=${size}`, materialPageSchema);
}
