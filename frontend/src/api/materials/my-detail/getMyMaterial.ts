import { apiErrors, apiGet } from "@/lib/api-client";
import { adminMaterialSchema, type AdminMaterial } from "../types";

export async function getMyMaterial(publicId: string): Promise<AdminMaterial | null> {
  try {
    return await apiGet(`/my/materials/${encodeURIComponent(publicId)}`, adminMaterialSchema);
  } catch (error) {
    if (error instanceof Error && error.message === apiErrors.notFound) return null;
    throw error;
  }
}
