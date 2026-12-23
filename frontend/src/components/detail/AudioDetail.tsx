import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import OpenInNewIcon from '@mui/icons-material/OpenInNew';
import { useLocale, useTranslations } from "next-intl";
import type { MaterialDetail } from "@/api/materials/types";
import { formatDuration, formatLongDate } from "@/components/material/format";
import { useMaterialText } from "@/components/material/useMaterialText";
import { Cover } from "@/components/ui/Cover";
import { StateMessage } from "@/components/ui/StateMessage";
import { Link } from "@/i18n/navigation";
import { ShareLink } from "./ShareLink";
import { Transcript } from "./Transcript";

// PUB-006.
export function AudioDetail({ detail }: { detail: MaterialDetail }) {
  const t = useTranslations();
  const locale = useLocale();
  const text = useMaterialText();
  const { material, audioUrl, transcript } = detail;
  const facts = [
    formatLongDate(material.publishedAt, locale),
    `${material.academicYear}–${material.academicYear + 1}, ${t(`filters.${material.semester}`)}`,
    material.durationSeconds ? formatDuration(material.durationSeconds) : null,
  ];

  return (
    <article>
      <Link href="/on-air" className="inline-flex items-center gap-2 text-meta text-navy underline">
        <ArrowBackIcon fontSize="small" />
        SEU On Air
      </Link>
      <div className="mt-8 grid gap-10 lg:grid-cols-[2fr_1fr]">
        <div className="flex flex-col gap-6">
          <div>
            <p className="text-eyebrow font-bold text-indigo">{text.eyebrow(material)}</p>
            <h1 className="mt-3 font-heading text-section text-navy lg:text-display">{material.title}</h1>
            <p className="mt-3 text-meta text-muted">{facts.filter(Boolean).join(" · ")}</p>
          </div>

          {/* აუდიოსერვისის ფლეერი სერვისის შერჩევის შემდეგ ჩაიდგმება. */}
          {audioUrl ? (
            <div className="rounded-base bg-surface p-6">
              <a
                href={audioUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center gap-2 text-body font-bold text-navy underline"
              >
                {t("audio.listen")}
                <OpenInNewIcon fontSize="small" />
              </a>
              <p className="mt-1 text-meta text-muted">{t("audio.newTab")}</p>
            </div>
          ) : (
            <StateMessage state="error" text={t("audio.unavailable")} />
          )}

          <p className="text-lead text-ink">{material.description}</p>
          <Transcript text={transcript} />
        </div>

        <aside className="flex flex-col gap-8">
          {material.coverUrl && <Cover image={material.coverUrl} sizes="(min-width: 1024px) 420px, 100vw" />}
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
