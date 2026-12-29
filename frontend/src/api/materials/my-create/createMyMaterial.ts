import { apiSend } from "@/lib/api-client";
import type { MaterialInput } from "../types";

export async function createMyMaterial(input: MaterialInput): Promise<void> {
  await apiSend("POST", "/my/materials", input);
}
