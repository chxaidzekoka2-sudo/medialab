import { apiSend } from "@/lib/api-client";
import type { ForgotInput } from "../types";

export async function forgotPassword(input: ForgotInput): Promise<void> {
  await apiSend("POST", "/auth/forgot", input);
}
