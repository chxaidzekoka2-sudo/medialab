import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { useLocale, useTranslations } from "next-intl";
import type { ReactNode } from "react";
import type { MaterialDetail } from "@/api/materials/types";
import { formatDuration, formatLongDate } from "@/components/material/format";
import { useMaterialText } from "@/components/material/useMaterialText";
import { ActiveSection } from "@/components/layout/activeSection";
import { Link } from "@/i18n/navigation";
import { AuthorsAndShare } from "./AuthorsAndShare";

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
    material.publishedAt ? formatLongDate(material.publishedAt, locale) : null,
    `${material.academicYear}–${material.academicYear + 1}, ${t(`filters.${material.semester}`)}`,
    material.durationSeconds ? formatDuration(material.durationSeconds) : null,
    material.photoCount ? t("material.photos", { count: material.photoCount }) : null,
  ];

  return (
    <article>
      <ActiveSection code={material.section.code} />
      <Link href={sectionPaths[material.section.code]} className="inline-flex items-center gap-2 text-meta text-navy underline">
        <ArrowBackIcon fontSize="small" />
        {material.section.brand}
      </Link>
      {/* ტელეფონზე ორივე სვეტი იშლება (contents) და რიგს order განსაზღვრავს:
          სათაური, ყდა, ფლეერი, აღწერა, ავტორები, ტექსტი, გაზიარება. */}
      <div className="mt-8 flex flex-col gap-6 lg:grid lg:grid-cols-[2fr_1fr] lg:gap-10">
        <div className="contents lg:flex lg:min-w-0 lg:flex-col lg:gap-6">
          <div className="order-1 lg:order-none">
            <p className="text-eyebrow font-bold text-indigo">{text.eyebrow(material)}</p>
            <h1 className="mt-3 font-heading text-section text-navy lg:text-display">{material.title}</h1>
            <p className="mt-3 text-meta text-muted">{facts.filter(Boolean).join(" · ")}</p>
          </div>
          <div className="order-3 min-w-0 lg:order-none">{media}</div>
          <p className="order-4 text-lead text-ink lg:order-none">{material.description}</p>
          {children && <div className="order-6 lg:order-none">{children}</div>}
        </div>

        <aside className="contents lg:flex lg:flex-col lg:gap-8">
          {aside && <div className="order-2 lg:order-none">{aside}</div>}
          <AuthorsAndShare authors={material.authors} shareable={Boolean(material.publishedAt)} authorsClassName="order-5 lg:order-none" shareClassName="order-7 lg:order-none" />
        </aside>
      </div>
    </article>
  );
}
