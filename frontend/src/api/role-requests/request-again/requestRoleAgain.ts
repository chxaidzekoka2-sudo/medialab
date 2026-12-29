import type { Role } from "@/api/auth/types";
import { apiSend } from "@/lib/api-client";

export async function requestRoleAgain(role: Role): Promise<void> {
  await apiSend("POST", "/role-requests", { role });
}
