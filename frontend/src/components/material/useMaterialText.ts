import { useTranslations } from "next-intl";
import type { Material } from "@/api/materials/types";
import { useSectionName } from "@/components/section/useSectionName";
import { formatDuration } from "./format";

// განყოფილების წარწერა და სურათზე დასადები ნიშანი ენის მიხედვით.
export function useMaterialText() {
  const t = useTranslations();
  const name = useSectionName();
  return {
    eyebrow: (m: Pick<Material, "section">) => `${m.section.brand.toUpperCase()} · ${name(m.section)}`,
    badge: (m: Material) => {
      if (m.durationSeconds) return formatDuration(m.durationSeconds);
      if (m.photoCount) return t("material.photos", { count: m.photoCount });
      return null;
    },
  };
}
