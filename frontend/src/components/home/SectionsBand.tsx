import ArrowForwardIcon from '@mui/icons-material/ArrowForward';
import { useTranslations } from "next-intl";
import { SectionLogo } from "@/components/section/SectionLogo";
import type { SectionView } from "@/components/section/sectionInfo";
import { Link } from "@/i18n/navigation";

export function SectionsBand({ sections }: { sections: SectionView[] }) {
  const t = useTranslations();

  return (
    <section className="bg-deep text-on-deep">
      <div className="mx-auto max-w-360 px-4 py-16 lg:px-20 lg:py-12">
        <div className="flex flex-col justify-between gap-4 lg:flex-row lg:items-end">
          <h2 className="font-heading text-section">{t("home.sectionsTitle")}</h2>
          <p className="max-w-120 text-body text-on-deep/80">{t("home.sectionsText")}</p>
        </div>
        <ul className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
          {sections.map((section) => (
            <li key={section.code} className="border-t-2 border-gold pt-6">
              <SectionLogo code={section.code} logoUrl={section.logoUrl} size="small" />
              <h3 className="mt-4 font-heading text-card">{section.brand}</h3>
              <p className="mt-1 text-meta font-bold text-gold">{section.name}</p>
              <p className="mt-3 text-detail text-on-deep/80">{t(`sections.${section.code}.text`)}</p>
              <Link href={section.href} className="mt-3 inline-flex items-center gap-2 text-meta font-bold hover:underline">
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
