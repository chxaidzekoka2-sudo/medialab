import { apiGet } from "@/lib/api-client";
import { loginOptionsSchema } from "../types";

// შეცდომისას Google-ის ღილაკი უბრალოდ არ ჩანს: პაროლით შესვლა მაინც მუშაობს.
export async function getLoginOptions(): Promise<{ google: boolean }> {
  return apiGet("/auth/options", loginOptionsSchema).catch(() => ({ google: false }));
}
