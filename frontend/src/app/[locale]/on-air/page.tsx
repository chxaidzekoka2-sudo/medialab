import type { Metadata } from "next";
import { useTranslations } from "next-intl";
import { getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { Suspense } from "react";
import { getMaterials } from "@/api/materials/list";
import { semesters, type MaterialsParams } from "@/api/materials/types";
import { getYears } from "@/api/materials/years";
import { AudioList } from "@/components/section/AudioList";
import { SectionHeading } from "@/components/section/SectionHeading";
import { TermFilter } from "@/components/section/TermFilter";
import { StateMessage } from "@/components/ui/StateMessage";

export const metadata: Metadata = { title: "SEU On Air" };

type SearchParams = PageProps<"/[locale]/on-air">["searchParams"];

async function Content({ searchParams }: { searchParams: SearchParams }) {
  await connection();
  const query = await searchParams;
  const year = Number(query.year);
  const params: MaterialsParams = {
    section: "ON_AIR",
    size: 10,
    year: Number.isInteger(year) && year > 2000 && year < 2100 ? year : undefined,
    semester: semesters.find((s) => s === query.semester),
  };

  const data = await Promise.all([getMaterials(params), getYears("ON_AIR")]).catch(() => null);
  if (!data) {
    const t = await getTranslations("states");
    return <StateMessage state="error" text={t("error")} />;
  }
  const [firstPage, years] = data;

  return (
    <div className="flex flex-col gap-6">
      <TermFilter years={years} year={params.year} semester={params.semester} />
      <AudioList params={params} firstPage={firstPage} />
    </div>
  );
}

export default function OnAirPage({ searchParams }: PageProps<"/[locale]/on-air">) {
  const t = useTranslations();

  return (
    <main className="mx-auto flex max-w-360 flex-col gap-8 px-4 py-12 lg:px-20">
      <SectionHeading code="ON_AIR" brand="SEU On Air" subtitle={t("onAir.subtitle")} />
      <Suspense fallback={<StateMessage state="loading" text={t("states.loading")} />}>
        <Content searchParams={searchParams} />
      </Suspense>
    </main>
  );
}
