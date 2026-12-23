"use client";

import { useTranslations } from "next-intl";
import { useNews } from "@/api/news/list";
import type { NewsPage, NewsParams } from "@/api/news/types";
import { formatDate } from "@/components/material/format";
import { Button } from "@/components/ui/Button";
import { Card } from "@/components/ui/Card";
import { StateMessage } from "@/components/ui/StateMessage";

type Props = { params: NewsParams; firstPage: NewsPage; emptyText: string };

export function NewsList({ params, firstPage, emptyText }: Props) {
  const t = useTranslations();
  const { data, hasNextPage, fetchNextPage, isFetchingNextPage, isError } = useNews(params, firstPage);
  const items = [...new Map(data.pages.flatMap((p) => p.items).map((n) => [n.publicId, n])).values()];

  if (items.length === 0) return <StateMessage state="empty" text={emptyText} />;

  return (
    <>
      <ul className="grid gap-x-12 gap-y-14 sm:grid-cols-2 lg:grid-cols-3">
        {items.map((news) => (
          <li key={news.publicId}>
            <Card
              href={`/news/${news.publicId}`}
              image={news.imageUrl}
              eyebrow={`${news.academicYear}–${news.academicYear + 1} · ${t(`filters.${news.semester}`)}`}
              title={news.title}
              meta={formatDate(news.publishedAt)}
            />
          </li>
        ))}
      </ul>
      {isError && <StateMessage state="error" text={t("news.error")} />}
      {hasNextPage && (
        <div className="flex justify-center">
          <Button onClick={() => fetchNextPage()} disabled={isFetchingNextPage}>
            {isFetchingNextPage ? t("states.loading") : t("home.showMore")}
          </Button>
        </div>
      )}
    </>
  );
}
