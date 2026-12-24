import { SectionLogo } from "./SectionLogo";
import type { SectionView } from "./sectionInfo";

type Props = { section: SectionView; subtitle: string };

export function SectionHeading({ section, subtitle }: Props) {
  return (
    <div className="flex items-center gap-5">
      <SectionLogo code={section.code} logoUrl={section.logoUrl} size="large" />
      <div>
        <h1 className="font-heading text-section text-navy">{section.brand}</h1>
        <p className="text-lead text-muted">
          {section.name} · {subtitle}
        </p>
      </div>
    </div>
  );
}
