import { apiErrors, apiGet } from "@/lib/api-client";
import { versionSchema, type Version } from "../types";

export async function getVersion(publicId: string, number: number): Promise<Version | null> {
  try {
    return await apiGet(`/admin/materials/${encodeURIComponent(publicId)}/versions/${number}`, versionSchema);
  } catch (error) {
    if (error instanceof Error && error.message === apiErrors.notFound) return null;
    throw error;
  }
}
