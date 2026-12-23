import { apiGet } from "@/lib/api-client";
import { adminNewsPageSchema, type AdminNewsPage } from "../types";

export function getAdminNews(page = 0): Promise<AdminNewsPage> {
  return apiGet(`/admin/news?page=${page}`, adminNewsPageSchema);
}
