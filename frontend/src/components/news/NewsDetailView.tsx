import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { useLocale, useTranslations } from "next-intl";
import type { NewsDetail } from "@/api/news/types";
import { AuthorsAndShare } from "@/components/detail/AuthorsAndShare";
import { formatLongDate } from "@/components/material/format";
import { Cover } from "@/components/ui/Cover";
import { Paragraphs } from "@/components/ui/Paragraphs";
import { Link } from "@/i18n/navigation";

export function NewsDetailView({ detail }: { detail: NewsDetail }) {
  const t = useTranslations();
  const locale = useLocale();
  const { news, body } = detail;
  const term = `${news.academicYear}–${news.academicYear + 1}, ${t(`filters.${news.semester}`)}`;

  return (
    <article>
      <Link href="/news" className="inline-flex items-center gap-2 text-meta text-navy underline">
        <ArrowBackIcon fontSize="small" />
        {t("nav.news")}
      </Link>
      <div className="mt-8 grid gap-10 lg:grid-cols-[2fr_1fr]">
        <div className="flex min-w-0 flex-col gap-6">
          <div>
            <h1 className="font-heading text-section text-navy lg:text-display">{news.title}</h1>
            <p className="mt-3 text-meta text-muted">{formatLongDate(news.publishedAt, locale)} · {term}</p>
          </div>
          {news.imageUrl && <Cover image={news.imageUrl} sizes="(min-width: 1024px) 830px, 100vw" preload />}
          <Paragraphs text={body} />
        </div>
        <aside className="flex flex-col gap-8">
          <AuthorsAndShare authors={news.authors} />
        </aside>
      </div>
    </article>
  );
}
