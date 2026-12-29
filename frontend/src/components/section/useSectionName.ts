import { useLocale, useTranslations } from "next-intl";
import type { SiteSection } from "@/api/sections/types";

// ქართული სახელი პანელიდან იცვლება, ინგლისური თარგმანის ფაილშია.
export function useSectionName() {
  const t = useTranslations("sections");
  const locale = useLocale();
  return ({ code, nameGe }: Pick<SiteSection, "code" | "nameGe">) => (locale === "ge" && nameGe) || t(`${code}.name`);
}
