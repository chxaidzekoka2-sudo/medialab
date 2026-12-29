import { apiSend } from "@/lib/api-client";
import type { SectionsInput } from "../types";

export async function updateSections(input: SectionsInput): Promise<void> {
  await apiSend("PUT", "/admin/sections", input);
}
