import { apiSend } from "@/lib/api-client";
import { meSchema, type GoogleCompleteInput, type Me } from "../types";

export async function completeGoogle(input: GoogleCompleteInput): Promise<Me> {
  const response = await apiSend("POST", "/auth/google/complete", input);
  return meSchema.parse(await response.json());
}
