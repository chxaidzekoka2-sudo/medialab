import ArrowForwardIcon from '@mui/icons-material/ArrowForward';
import { useTranslations } from "next-intl";
import type { SiteSection } from "@/api/sections/types";
import { SectionIcon } from "@/components/material/SectionIcon";
import { sectionLinks } from "@/components/material/sectionLinks";
import { useSectionName } from "@/components/section/useSectionName";
import { Link } from "@/i18n/navigation";

export function SectionsBand({ sections }: { sections: SiteSection[] }) {
  const t = useTranslations();
  const name = useSectionName();
  // SEU Stories ამ ბლოკში არ არის: ის ცალკე გვერდია და მენიუდან იხსნება.
  const band = sections.flatMap(({ code, ...rest }) => (code === "STORIES" ? [] : [{ code, ...rest }]));

  return (
    <section className="bg-navy text-white">
      <div className="mx-auto max-w-360 px-4 py-16 lg:px-20 lg:py-12">
        <div className="flex flex-col justify-between gap-4 lg:flex-row lg:items-end">
          <h2 className="font-heading text-section">{t("home.sectionsTitle")}</h2>
          <p className="max-w-120 text-body text-white/80">{t("home.sectionsText")}</p>
        </div>
        <ul className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
          {band.map((section) => (
            <li key={section.code} className="border-t-2 border-gold pt-6">
              <span className="flex size-12 items-center justify-center rounded-base bg-indigo text-sky">
                <SectionIcon code={section.code} />
              </span>
              <h3 className="mt-4 font-heading text-card">{section.brand}</h3>
              <p className="mt-1 text-meta font-bold text-gold">{name(section)}</p>
              <p className="mt-3 text-detail text-white/80">{t(`sections.${section.code}.text`)}</p>
              <Link href={sectionLinks[section.code]} className="mt-3 inline-flex items-center gap-2 text-meta font-bold hover:underline">
                {t("home.viewSection")}
                <ArrowForwardIcon fontSize="small" />
              </Link>
            </li>
          ))}
        </ul>
      </div>
    </section>
  );
}
