import { useTranslations } from "next-intl";
import { getLocale, getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { Suspense } from "react";
import { getMaterials } from "@/api/materials/list";
import { HOME_PAGE_SIZE } from "@/api/materials/list/getMaterials";
import { sectionCodes } from "@/api/materials/types";
import { getSections } from "@/api/sections/list";
import { sectionViews } from "@/components/section/sectionInfo";
import { HomeFeed } from "@/components/home/HomeFeed";
import { StateMessage } from "@/components/ui/StateMessage";

async function Feed() {
  await connection(); // მასალები ყოველ მოთხოვნაზე ახლიდან იკითხება
  const [firstPage, sections, t, locale] = await Promise.all([
    getMaterials({ size: HOME_PAGE_SIZE, home: true }).catch(() => null),
    getSections().catch(() => null),
    getTranslations("sections"),
    getLocale(),
  ]);

  if (!firstPage) {
    const states = await getTranslations("states");
    return (
      <div className="mx-auto max-w-360 px-4 pb-16 lg:px-20">
        <StateMessage state="error" text={states("error")} />
      </div>
    );
  }
  return <HomeFeed firstPage={firstPage} sections={sectionViews(sectionCodes, sections, locale, (code) => t(`${code}.name`))} />;
}

export default function HomePage() {
  const t = useTranslations();

  return (
    <main>
      <div className="mx-auto max-w-360 px-4 pt-16 lg:px-20 lg:pt-12">
        <div className="mb-10 flex flex-col justify-between gap-4 border-b border-navy pb-8 lg:flex-row lg:pb-5 lg:items-end">
          <div>
            <div className="mb-4 h-1 w-12 bg-gold" />
            <h1 className="font-heading text-section text-navy">{t("home.newTitle")}</h1>
          </div>
          <p className="max-w-120 text-body text-muted">{t("home.newText")}</p>
        </div>
      </div>
      <Suspense
        fallback={
          <div className="mx-auto max-w-360 px-4 pb-16 lg:px-20">
            <StateMessage state="loading" text={t("states.loading")} />
          </div>
        }
      >
        <Feed />
      </Suspense>
    </main>
  );
}
