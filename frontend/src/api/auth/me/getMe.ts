import { apiErrors, apiGet } from "@/lib/api-client";
import { meSchema, type Me } from "../types";

// null ნიშნავს, რომ მომხმარებელი შესული არ არის.
export async function getMe(): Promise<Me | null> {
  try {
    return await apiGet("/auth/me", meSchema);
  } catch (error) {
    if (error instanceof Error && error.message === apiErrors.unauthorized) return null;
    throw error;
  }
}
