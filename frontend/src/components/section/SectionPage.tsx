import { useTranslations } from "next-intl";
import { getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { Suspense } from "react";
import { getMaterials } from "@/api/materials/list";
import { semesters, type MaterialsParams, type SectionCode } from "@/api/materials/types";
import { getYears } from "@/api/materials/years";
import { StateMessage } from "@/components/ui/StateMessage";
import { AudioList } from "./AudioList";
import { CardList } from "./CardList";
import { SectionHeading } from "./SectionHeading";
import { TermFilter } from "./TermFilter";

type SearchParams = Promise<Record<string, string | string[] | undefined>>;
type Props = { code: SectionCode; brand: string; searchParams: SearchParams };

async function Content({ code, searchParams }: { code: SectionCode; searchParams: SearchParams }) {
  await connection();
  const query = await searchParams;
  const year = Number(query.year);
  const params: MaterialsParams = {
    section: code,
    // აუდიო ცხრილია (10 ხაზი), დანარჩენი ბარათების ბადე (12).
    size: code === "ON_AIR" ? 10 : 12,
    year: Number.isInteger(year) && year > 2000 && year < 2100 ? year : undefined,
    semester: semesters.find((s) => s === query.semester),
  };

  const t = await getTranslations("states");
  const data = await Promise.all([getMaterials(params), getYears(code)]).catch(() => null);
  if (!data) return <StateMessage state="error" text={t("error")} />;

  const [firstPage, years] = data;
  const emptyText = t(params.year || params.semester ? "noMatch" : "empty");
  const List = code === "ON_AIR" ? AudioList : CardList;

  return (
    <div className="flex flex-col gap-8">
      <TermFilter years={years} year={params.year} semester={params.semester} />
      <List params={params} firstPage={firstPage} emptyText={emptyText} />
    </div>
  );
}

export function SectionPage({ code, brand, searchParams }: Props) {
  const t = useTranslations();

  return (
    <main className="mx-auto flex max-w-360 flex-col gap-8 px-4 py-12 lg:px-20">
      <SectionHeading code={code} brand={brand} subtitle={t(`sections.${code}.subtitle`)} />
      <Suspense fallback={<StateMessage state="loading" text={t("states.loading")} />}>
        <Content code={code} searchParams={searchParams} />
      </Suspense>
    </main>
  );
}
