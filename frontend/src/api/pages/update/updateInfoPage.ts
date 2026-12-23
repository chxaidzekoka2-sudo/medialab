import { apiSend } from "@/lib/api-client";
import type { InfoPageCode, InfoPageInput } from "../types";

export async function updateInfoPage(code: InfoPageCode, input: InfoPageInput): Promise<void> {
  await apiSend("PUT", `/admin/pages/${code}`, input);
}
