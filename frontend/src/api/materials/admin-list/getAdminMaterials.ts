import { apiGet } from "@/lib/api-client";
import { adminMaterialPageSchema, type AdminMaterialPage } from "../types";

export function getAdminMaterials(page = 0): Promise<AdminMaterialPage> {
  return apiGet(`/admin/materials?page=${page}`, adminMaterialPageSchema);
}
