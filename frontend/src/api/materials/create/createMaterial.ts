import { apiSend } from "@/lib/api-client";
import type { MaterialInput } from "../types";

export async function createMaterial(input: MaterialInput): Promise<void> {
  await apiSend("POST", "/admin/materials", input);
}
