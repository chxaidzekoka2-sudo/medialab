import { apiSend } from "@/lib/api-client";
import type { RegisterInput } from "../types";

export async function register(input: RegisterInput): Promise<void> {
  await apiSend("POST", "/auth/register", input);
}
