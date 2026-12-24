import { apiSend } from "@/lib/api-client";
import type { TokenPasswordInput } from "../types";

export async function confirmEmail(input: TokenPasswordInput): Promise<void> {
  await apiSend("POST", "/auth/confirm", input);
}
