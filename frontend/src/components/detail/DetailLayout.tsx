import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { useLocale, useTranslations } from "next-intl";
import type { ReactNode } from "react";
import type { MaterialDetail } from "@/api/materials/types";
import { formatDuration, formatLongDate } from "@/components/material/format";
import { useMaterialText } from "@/components/material/useMaterialText";
import { Link } from "@/i18n/navigation";
import { ShareLink } from "./ShareLink";

const sectionPaths = { PRINT_MEDIA: "/print-media", ON_AIR: "/on-air", TV: "/tv", FRAME: "/frame" } as const;

type Props = {
  material: MaterialDetail["material"];
  media: ReactNode; // ფლეერი ან ფოტოები, აღწერის ზემოთ
  children?: ReactNode; // აღწერის ქვემოთ
  aside?: ReactNode; // ავტორების ზემოთ
};

// მასალის გვერდის საერთო ნაწილი (PUB-006): სათაური, აღწერა, ავტორები, გაზიარება.
export function DetailLayout({ material, media, children, aside }: Props) {
  const t = useTranslations();
  const locale = useLocale();
  const text = useMaterialText();
  const facts = [
    formatLongDate(material.publishedAt, locale),
    `${material.academicYear}–${material.academicYear + 1}, ${t(`filters.${material.semester}`)}`,
    material.durationSeconds ? formatDuration(material.durationSeconds) : null,
    material.photoCount ? t("material.photos", { count: material.photoCount }) : null,
  ];

  return (
    <article>
      <Link href={sectionPaths[material.section.code]} className="inline-flex items-center gap-2 text-meta text-navy underline">
        <ArrowBackIcon fontSize="small" />
        {material.section.brand}
      </Link>
      <div className="mt-8 grid gap-10 lg:grid-cols-[2fr_1fr]">
        <div className="flex min-w-0 flex-col gap-6">
          <div>
            <p className="text-eyebrow font-bold text-indigo">{text.eyebrow(material)}</p>
            <h1 className="mt-3 font-heading text-section text-navy lg:text-display">{material.title}</h1>
            <p className="mt-3 text-meta text-muted">{facts.filter(Boolean).join(" · ")}</p>
          </div>
          {media}
          <p className="text-lead text-ink">{material.description}</p>
          {children}
        </div>

        <aside className="flex flex-col gap-8">
          {aside}
          <section>
            <h2 className="font-heading text-card text-navy">{t("detail.authors")}</h2>
            <ul className="divide-y divide-line">
              {material.authors.map((author, index) => (
                <li key={index} className="py-3">
                  <p className="text-body font-bold text-ink">{author.firstName} {author.lastName}</p>
                  <p className="text-meta text-muted">{author.role}</p>
                </li>
              ))}
            </ul>
          </section>
          <section>
            <h2 className="mb-3 font-heading text-card text-navy">{t("detail.share")}</h2>
            <ShareLink />
          </section>
        </aside>
      </div>
    </article>
  );
}
