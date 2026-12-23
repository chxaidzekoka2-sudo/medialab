import { apiSend } from "@/lib/api-client";

export async function logout(): Promise<void> {
  await apiSend("POST", "/auth/logout");
}
