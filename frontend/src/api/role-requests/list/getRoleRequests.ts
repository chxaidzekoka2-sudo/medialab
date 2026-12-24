import { apiGet } from "@/lib/api-client";
import { roleRequestPageSchema, type RoleRequestPage } from "../types";

export function getRoleRequests(page = 0): Promise<RoleRequestPage> {
  return apiGet(`/admin/role-requests?page=${page}`, roleRequestPageSchema);
}
