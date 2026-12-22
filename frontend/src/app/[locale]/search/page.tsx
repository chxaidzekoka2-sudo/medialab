import { useTranslations } from "next-intl";
import { getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { Suspense } from "react";
import { getMaterials } from "@/api/materials/list";
import { SearchResults } from "@/components/search/SearchResults";
import { StateMessage } from "@/components/ui/StateMessage";

type SearchParams = PageProps<"/[locale]/search">["searchParams"];

async function Content({ searchParams }: { searchParams: SearchParams }) {
  await connection();
  const query = await searchParams;
  const author = (typeof query.author === "string" ? query.author : "").trim().slice(0, 100);
  const t = await getTranslations();
  const title = (text: string) => <h1 className="mb-3 font-heading text-section text-navy">{text}</h1>;

  if (!author) {
    return (
      <>
        {title(t("search.heading"))}
        <StateMessage state="empty" text={t("search.prompt")} />
      </>
    );
  }

  const params = { author, size: 12 };
  const firstPage = await getMaterials(params).catch(() => null);

  return (
    <>
      {title(t("search.title", { query: author }))}
      {firstPage ? (
        <SearchResults params={params} firstPage={firstPage} />
      ) : (
        <StateMessage state="error" text={t("states.error")} />
      )}
    </>
  );
}

export default function SearchPage({ searchParams }: PageProps<"/[locale]/search">) {
  const t = useTranslations("states");

  return (
    <main className="mx-auto max-w-360 px-4 py-12 lg:px-20">
      <Suspense fallback={<StateMessage state="loading" text={t("loading")} />}>
        <Content searchParams={searchParams} />
      </Suspense>
    </main>
  );
}
