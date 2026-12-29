import { apiGet } from "@/lib/api-client";
import { auditPageSchema, type AuditPage } from "../types";

export function getAudit(page = 0): Promise<AuditPage> {
  return apiGet(`/admin/audit?page=${page}`, auditPageSchema);
}
