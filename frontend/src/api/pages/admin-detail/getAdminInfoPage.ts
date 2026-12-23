import { apiGet } from "@/lib/api-client";
import { adminInfoPageSchema, type AdminInfoPage, type InfoPageCode } from "../types";

export function getAdminInfoPage(code: InfoPageCode): Promise<AdminInfoPage> {
  return apiGet(`/admin/pages/${code}`, adminInfoPageSchema);
}
