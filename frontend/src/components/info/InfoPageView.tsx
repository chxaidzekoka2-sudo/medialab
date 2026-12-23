import { getLocale, getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { Suspense } from "react";
import { getInfoPage } from "@/api/pages/get";
import type { InfoPageCode } from "@/api/pages/types";
import { Paragraphs } from "@/components/ui/Paragraphs";
import { StateMessage } from "@/components/ui/StateMessage";

async function Content({ code }: { code: InfoPageCode }) {
  await connection();
  const t = await getTranslations("info");
  const page = await getInfoPage(code, await getLocale()).catch(() => "error" as const);

  if (page === "error") return <StateMessage state="error" text={t("error")} />;
  if (!page) return <StateMessage state="empty" text={t("empty")} />;

  return (
    <article className="flex max-w-3xl flex-col gap-8">
      <h1 className="font-heading text-section text-navy">{page.title}</h1>
      <Paragraphs text={page.body} />
    </article>
  );
}

export async function InfoPageView({ code }: { code: InfoPageCode }) {
  const t = await getTranslations("states");

  return (
    <main className="mx-auto max-w-360 px-4 py-12 lg:px-20">
      <Suspense fallback={<StateMessage state="loading" text={t("loading")} />}>
        <Content code={code} />
      </Suspense>
    </main>
  );
}
