import { apiPost } from "@/lib/api-client";

export async function logout(): Promise<void> {
  await apiPost("/auth/logout");
}
