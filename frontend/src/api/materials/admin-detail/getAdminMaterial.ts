import { apiErrors, apiGet } from "@/lib/api-client";
import { adminMaterialSchema, type AdminMaterial } from "../types";

export async function getAdminMaterial(publicId: string): Promise<AdminMaterial | null> {
  try {
    return await apiGet(`/admin/materials/${encodeURIComponent(publicId)}`, adminMaterialSchema);
  } catch (error) {
    if (error instanceof Error && error.message === apiErrors.notFound) return null;
    throw error;
  }
}
