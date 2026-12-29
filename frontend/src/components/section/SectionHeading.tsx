import { useTranslations } from "next-intl";
import type { SiteSection } from "@/api/sections/types";
import { SectionLogo } from "./SectionLogo";
import { useSectionName } from "./useSectionName";

export function SectionHeading({ section }: { section: SiteSection }) {
  const t = useTranslations("sections");
  const name = useSectionName();
  return (
    <div className="flex items-center gap-5">
      <SectionLogo code={section.code} logoUrl={section.logoUrl} />
      <div>
        <h1 className="font-heading text-section text-navy">{section.brand}</h1>
        <p className="text-lead text-muted">
          {name(section)} · {t(`${section.code}.subtitle`)}
        </p>
      </div>
    </div>
  );
}
