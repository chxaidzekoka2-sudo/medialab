import { apiGet } from "@/lib/api-client";
import { adminMaterialPageSchema, type AdminMaterialPage } from "@/api/materials/types";

export function getMyMaterials(page = 0): Promise<AdminMaterialPage> {
  return apiGet(`/panel/materials?page=${page}`, adminMaterialPageSchema);
}
