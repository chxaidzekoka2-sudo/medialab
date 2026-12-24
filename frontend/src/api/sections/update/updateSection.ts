import { apiSend } from "@/lib/api-client";
import type { SectionCode } from "@/api/materials/types";
import type { SectionInput } from "../types";

export async function updateSection(code: SectionCode, input: SectionInput): Promise<void> {
  await apiSend("PUT", `/admin/sections/${code}`, input);
}
