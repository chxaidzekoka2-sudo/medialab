import { useLocale, useTranslations } from "next-intl";
import type { Material } from "@/api/materials/types";
import { formatDuration } from "./format";

// განყოფილების წარწერა და სურათზე დასადები ნიშანი ენის მიხედვით.
export function useMaterialText() {
  const t = useTranslations();
  const locale = useLocale();
  // ქართული სახელი ბაზიდანაა (ადმინი ცვლის), ინგლისური – თარგმანიდან.
  const name = (m: Material) => (locale === "ge" ? m.section.nameGe : t(`sections.${m.section.code}.name`));
  return {
    eyebrow: (m: Material) => `${m.section.brand.toUpperCase()} · ${name(m)}`,
    badge: (m: Material) => {
      if (m.durationSeconds) return formatDuration(m.durationSeconds);
      if (m.photoCount) return t("material.photos", { count: m.photoCount });
      return null;
    },
  };
}
