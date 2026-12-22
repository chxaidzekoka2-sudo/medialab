import type { Material } from "@/api/materials/types";
import { materialHref, materialMeta } from "@/components/material/format";
import { SectionIcon } from "@/components/material/SectionIcon";
import { useMaterialText } from "@/components/material/useMaterialText";
import { Cover } from "@/components/ui/Cover";
import { Link } from "@/i18n/navigation";

export function SideList({ materials }: { materials: Material[] }) {
  const text = useMaterialText();

  return (
    <ul className="divide-y divide-line">
      {materials.map((material) => {
        const badge = text.badge(material);
        return (
          <li key={material.publicId} className="py-6 first:pt-0">
            <Link href={materialHref(material)} className="group flex gap-5">
              <div className="w-28 shrink-0 sm:w-44">
                <Cover
                  image={material.coverUrl}
                  badge={badge ? { icon: <SectionIcon code={material.section.code} fontSize="inherit" />, text: badge } : undefined}
                  badgeSide="right"
                  sizes="176px"
                />
              </div>
              <div className="min-w-0">
                <p className="text-eyebrow font-bold text-indigo">{text.eyebrow(material)}</p>
                <h3 className="mt-1 font-heading text-card text-navy group-hover:underline">{material.title}</h3>
                <p className="mt-2 text-meta text-muted">{materialMeta(material)}</p>
              </div>
            </Link>
          </li>
        );
      })}
    </ul>
  );
}
