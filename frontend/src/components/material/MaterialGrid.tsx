import type { Material } from "@/api/materials/types";
import { Card } from "@/components/ui/Card";
import { materialHref, materialMeta } from "./format";
import { SectionIcon } from "./SectionIcon";
import { useMaterialText } from "./useMaterialText";

export function MaterialGrid({ materials, columns = 3 }: { materials: Material[]; columns?: 3 | 4 }) {
  const text = useMaterialText();

  return (
    <ul className={`grid gap-y-14 sm:grid-cols-2 ${columns === 4 ? "gap-x-6 lg:grid-cols-4" : "gap-x-12 lg:grid-cols-3"}`}>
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
