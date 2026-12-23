import type { Metadata } from "next";
import { useTranslations } from "next-intl";
import { getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { Suspense } from "react";
import { semesters } from "@/api/materials/types";
import { getNews } from "@/api/news/list";
import type { NewsParams } from "@/api/news/types";
import { getNewsYears } from "@/api/news/years";
import { NewsList } from "@/components/news/NewsList";
import { TermFilter } from "@/components/section/TermFilter";
import { StateMessage } from "@/components/ui/StateMessage";

type Props = PageProps<"/[locale]/news">;

export async function generateMetadata(): Promise<Metadata> {
  const t = await getTranslations("nav");
  return { title: t("news") };
}

async function Content({ searchParams }: { searchParams: Props["searchParams"] }) {
  await connection();
  const query = await searchParams;
  const year = Number(query.year);
  const params: NewsParams = {
    year: Number.isInteger(year) && year > 2000 && year < 2100 ? year : undefined,
    semester: semesters.find((s) => s === query.semester),
  };

  const t = await getTranslations("news");
  const data = await Promise.all([getNews(params), getNewsYears()]).catch(() => null);
  if (!data) return <StateMessage state="error" text={t("error")} />;

  const [firstPage, years] = data;

  return (
    <div className="flex flex-col gap-8">
      <TermFilter years={years} year={params.year} semester={params.semester} />
      <NewsList params={params} firstPage={firstPage} emptyText={t(params.year || params.semester ? "noMatch" : "empty")} />
    </div>
  );
}

export default function NewsPage({ searchParams }: Props) {
  const t = useTranslations();

  return (
    <main className="mx-auto flex max-w-360 flex-col gap-8 px-4 py-12 lg:px-20">
      <h1 className="font-heading text-section text-navy">{t("nav.news")}</h1>
      <Suspense fallback={<StateMessage state="loading" text={t("states.loading")} />}>
        <Content searchParams={searchParams} />
      </Suspense>
    </main>
  );
}
