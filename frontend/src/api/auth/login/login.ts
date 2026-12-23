import { apiPost } from "@/lib/api-client";
import { meSchema, type LoginInput, type Me } from "../types";

export async function login(input: LoginInput): Promise<Me> {
  const response = await apiPost("/auth/login", input);
  return meSchema.parse(await response.json());
}
