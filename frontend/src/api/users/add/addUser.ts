import { apiSend } from "@/lib/api-client";
import type { AddUserInput } from "../types";

export async function addUser(input: AddUserInput): Promise<void> {
  await apiSend("POST", "/admin/users", input);
}
