import type { Material } from "@/api/materials/types";
import { materialHref, materialMeta } from "@/components/material/format";
import { SectionIcon } from "@/components/material/SectionIcon";
import { useMaterialText } from "@/components/material/useMaterialText";
import { Cover } from "@/components/ui/Cover";
import { Link } from "@/i18n/navigation";

export function Featured({ material }: { material: Material }) {
  const text = useMaterialText();
  const badge = text.badge(material);

  return (
    <Link href={materialHref(material)} className="group block">
      <Cover
        image={material.coverUrl}
        badge={badge ? { icon: <SectionIcon code={material.section.code} fontSize="inherit" />, text: badge } : undefined}
        sizes="(min-width: 1024px) 742px, 100vw"
        preload
      />
      <p className="mt-6 text-eyebrow font-bold text-indigo">{text.eyebrow(material)}</p>
      <h2 className="mt-3 font-heading text-section text-navy group-hover:underline lg:text-display">{material.title}</h2>
      <p className="mt-4 text-lead text-ink">{material.description}</p>
      <p className="mt-4 text-meta text-muted">{materialMeta(material)}</p>
    </Link>
  );
}
