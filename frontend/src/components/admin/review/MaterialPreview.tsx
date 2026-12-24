import { useTranslations } from "next-intl";
import type { AdminMaterial } from "@/api/materials/types";
import { Cover } from "@/components/ui/Cover";
import { Paragraphs } from "@/components/ui/Paragraphs";

// მასალა წასაკითხად (რედაქტორი ამოწმებს გადაწყვეტილებამდე). ბმულები ახალ ჩანართში იხსნება.
export function MaterialPreview({ item }: { item: AdminMaterial }) {
  const t = useTranslations();
  const links = [item.pdfUrl, item.audioUrl, item.videoUrl].filter((link): link is string => Boolean(link));

  return (
    <article className="grid gap-8 lg:grid-cols-[2fr_1fr]">
      <div className="flex min-w-0 flex-col gap-4">
        <p className="text-eyebrow font-bold text-indigo">{t(`sections.${item.section}.name`)}</p>
        <h2 className="font-heading text-section text-navy">{item.title || "—"}</h2>
        <p className="text-meta text-muted">
          {item.academicYear}–{item.academicYear + 1}, {t(`filters.${item.semester}`)}
        </p>
        {item.description && <Paragraphs text={item.description} />}
        <div className="flex flex-col gap-1">
          <p className="text-meta text-muted">{t("admin.review.work")}</p>
          {links.map((link) => (
            <a key={link} href={link} target="_blank" rel="noopener noreferrer" className="break-all text-body text-navy underline">
              {link}
            </a>
          ))}
          {item.photos.length > 0 && <p className="text-body">{t("admin.review.photosCount", { count: item.photos.length })}</p>}
          {links.length === 0 && item.photos.length === 0 && <p className="text-body">—</p>}
        </div>
        {item.transcript && (
          <div>
            <p className="text-meta text-muted">{t("audio.transcript")}</p>
            <Paragraphs text={item.transcript} />
          </div>
        )}
      </div>
      <aside className="flex flex-col gap-6">
        <Cover image={item.coverUrl} sizes="(min-width: 1024px) 400px, 100vw" />
        <div>
          <p className="font-heading text-card text-navy">{t("detail.authors")}</p>
          <ul className="mt-2 flex flex-col gap-2">
            {item.authors.map((author, index) => (
              <li key={index}>
                <p className="text-body font-bold">
                  {author.firstName} {author.lastName}
                </p>
                <p className="text-meta text-muted">{author.role}</p>
              </li>
            ))}
          </ul>
        </div>
      </aside>
    </article>
  );
}
