import { apiSend } from "@/lib/api-client";
import type { MaterialInput } from "@/api/materials/types";

export async function createMyMaterial(input: MaterialInput): Promise<void> {
  await apiSend("POST", "/panel/materials", input);
}
