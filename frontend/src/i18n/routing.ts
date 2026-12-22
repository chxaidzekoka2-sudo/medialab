import { defineRouting } from "next-intl/routing";

export const routing = defineRouting({
  locales: ["ge", "en"],
  defaultLocale: "ge",
  // ძირითადი ენა ყოველთვის ქართულია, ბრაუზერის ენას არ ვითვალისწინებთ.
  localeDetection: false,
});
