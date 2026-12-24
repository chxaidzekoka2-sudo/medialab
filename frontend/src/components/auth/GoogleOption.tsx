import { connection } from "next/server";
import { getLoginOptions } from "@/api/auth/options";
import { GoogleButton } from "./GoogleButton";

// Google-ის ღილაკი მხოლოდ მაშინ, როცა სერვერზე გასაღებია (TD-2.7).
export async function GoogleOption() {
  await connection();
  const { google } = await getLoginOptions();
  return google ? <GoogleButton /> : null;
}
