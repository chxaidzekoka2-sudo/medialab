import ArrowForwardIcon from '@mui/icons-material/ArrowForward';
import { useTranslations } from "next-intl";
import { sectionCodes } from "@/api/materials/types";
import { SectionIcon } from "@/components/material/SectionIcon";
import { Link } from "@/i18n/navigation";

const sections = {
  PRINT_MEDIA: { href: "/print-media", brand: "SEU Print Media" },
  ON_AIR: { href: "/on-air", brand: "SEU On Air" },
  TV: { href: "/tv", brand: "SEU TV" },
  FRAME: { href: "/frame", brand: "SEU Frame" },
} as const;

export function SectionsBand() {
  const t = useTranslations();

  return (
    <section className="bg-navy text-white">
      <div className="mx-auto max-w-360 px-4 py-16 lg:px-20 lg:py-12">
        <div className="flex flex-col justify-between gap-4 lg:flex-row lg:items-end">
          <h2 className="font-heading text-section">{t("home.sectionsTitle")}</h2>
          <p className="max-w-120 text-body text-white/80">{t("home.sectionsText")}</p>
        </div>
        <ul className="mt-8 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
          {sectionCodes.map((code) => (
            <li key={code} className="border-t-2 border-gold pt-6">
              <span className="flex size-12 items-center justify-center rounded-base bg-indigo text-sky">
                <SectionIcon code={code} />
              </span>
              <h3 className="mt-4 font-heading text-card">{sections[code].brand}</h3>
              <p className="mt-1 text-meta font-bold text-gold">{t(`sections.${code}.name`)}</p>
              <p className="mt-3 text-detail text-white/80">{t(`sections.${code}.text`)}</p>
              <Link href={sections[code].href} className="mt-3 inline-flex items-center gap-2 text-meta font-bold hover:underline">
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
