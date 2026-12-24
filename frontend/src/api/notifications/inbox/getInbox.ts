import { apiGet } from "@/lib/api-client";
import { inboxSchema, type Inbox } from "../types";

export function getInbox(): Promise<Inbox> {
  return apiGet("/panel/inbox", inboxSchema);
}
