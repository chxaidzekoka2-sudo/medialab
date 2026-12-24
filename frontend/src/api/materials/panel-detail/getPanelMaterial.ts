import { apiErrors, apiGet } from "@/lib/api-client";
import { adminMaterialSchema, type AdminMaterial } from "../types";

// საკუთარი მასალა; რედაქტორისთვის – გაგზავნილიც. სხვისი „ვერ მოიძებნა“.
export async function getPanelMaterial(publicId: string): Promise<AdminMaterial | null> {
  try {
    return await apiGet(`/panel/materials/${encodeURIComponent(publicId)}`, adminMaterialSchema);
  } catch (error) {
    if (error instanceof Error && error.message === apiErrors.notFound) return null;
    throw error;
  }
}
