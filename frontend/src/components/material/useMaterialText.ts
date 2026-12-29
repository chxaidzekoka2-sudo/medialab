import { useTranslations } from "next-intl";
import type { Material } from "@/api/materials/types";
import { formatDuration } from "./format";

// განყოფილების წარწერა და სურათზე დასადები ნიშანი ენის მიხედვით.
export function useMaterialText() {
  const t = useTranslations();
  return {
    eyebrow: (m: Pick<Material, "section">) => `${m.section.brand.toUpperCase()} · ${t(`sections.${m.section.code}.name`)}`,
    badge: (m: Material) => {
      if (m.durationSeconds) return formatDuration(m.durationSeconds);
      if (m.photoCount) return t("material.photos", { count: m.photoCount });
      return null;
    },
  };
}
