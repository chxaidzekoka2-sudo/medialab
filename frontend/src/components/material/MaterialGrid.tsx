import type { Material } from "@/api/materials/types";
import { Card } from "@/components/ui/Card";
import { materialHref, materialMeta } from "./format";
import { SectionIcon } from "./SectionIcon";
import { useMaterialText } from "./useMaterialText";

export function MaterialGrid({ materials }: { materials: Material[] }) {
  const text = useMaterialText();

  return (
    <ul className="grid gap-x-12 gap-y-14 sm:grid-cols-2 lg:grid-cols-3">
      {materials.map((m) => {
        const badge = text.badge(m);
        return (
          <li key={m.publicId}>
            <Card
              href={materialHref(m)}
              image={m.coverUrl}
              badge={badge ? { icon: <SectionIcon code={m.section.code} fontSize="inherit" />, text: badge } : undefined}
              eyebrow={text.eyebrow(m)}
              title={m.title}
              meta={materialMeta(m)}
            />
          </li>
        );
      })}
    </ul>
  );
}
