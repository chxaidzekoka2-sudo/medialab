import { apiSend } from "@/lib/api-client";
import type { TokenPasswordInput } from "../types";

export async function resetPassword(input: TokenPasswordInput): Promise<void> {
  await apiSend("POST", "/auth/reset", input);
}
