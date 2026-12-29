import { apiErrors, apiGet } from "@/lib/api-client";
import { versionPageSchema, type VersionPage } from "../types";

// null: ასეთი მასალა არ არსებობს.
export async function getVersions(publicId: string, page = 0): Promise<VersionPage | null> {
  try {
    return await apiGet(`/admin/materials/${encodeURIComponent(publicId)}/versions?page=${page}`, versionPageSchema);
  } catch (error) {
    if (error instanceof Error && error.message === apiErrors.notFound) return null;
    throw error;
  }
}
