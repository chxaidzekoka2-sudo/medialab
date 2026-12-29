import { apiGet } from "@/lib/api-client";
import { adminMaterialPageSchema, type AdminMaterialPage } from "../types";

export function getMyMaterials(page = 0): Promise<AdminMaterialPage> {
  return apiGet(`/my/materials?page=${page}`, adminMaterialPageSchema);
}
