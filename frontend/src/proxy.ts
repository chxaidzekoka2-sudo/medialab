import createMiddleware from "next-intl/middleware";
import { routing } from "./i18n/routing";

export default createMiddleware(routing);

// /api, Next.js-ის შიდა მისამართები და ფაილები ენის გარეშეა.
export const config = { matcher: "/((?!api|_next|.*\\..*).*)" };
