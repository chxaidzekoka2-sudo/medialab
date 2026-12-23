import { apiErrors, apiGet } from "@/lib/api-client";
import { adminNewsSchema, type AdminNews } from "../types";

export async function getAdminNewsItem(publicId: string): Promise<AdminNews | null> {
  try {
    return await apiGet(`/admin/news/${encodeURIComponent(publicId)}`, adminNewsSchema);
  } catch (error) {
    if (error instanceof Error && error.message === apiErrors.notFound) return null;
    throw error;
  }
}
