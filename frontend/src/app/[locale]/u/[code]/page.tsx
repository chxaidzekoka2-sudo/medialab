import type { Metadata } from "next";
import { useTranslations } from "next-intl";
import { getTranslations } from "next-intl/server";
import { notFound } from "next/navigation";
import { connection } from "next/server";
import { Suspense } from "react";
import { getMaterials } from "@/api/materials/list";
import type { MaterialsParams } from "@/api/materials/types";
import { getProfile } from "@/api/profiles/detail";
import { CardList } from "@/components/section/CardList";
import { StateMessage } from "@/components/ui/StateMessage";

type Params = Promise<{ code: string }>;

export async function generateMetadata({ params }: { params: Params }): Promise<Metadata> {
  await connection();
  const profile = await getProfile((await params).code).catch(() => null);
  return { title: profile ? `${profile.firstName} ${profile.lastName}` : undefined };
}

// სტუდენტის საჯარო პროფილი (BRD 9): სახელი, გვარი და გამოქვეყნებული ნამუშევრები. ანგარიში არ სჭირდება.
async function Content({ params }: { params: Params }) {
  await connection();
  const { code } = await params;
  const t = await getTranslations();
  const profile = await getProfile(code).catch(() => "error" as const);
  if (profile === "error") return <StateMessage state="error" text={t("states.error")} />;
  if (!profile) notFound();

  const query: MaterialsParams = { size: 12, profile: profile.code };
  const firstPage = await getMaterials(query).catch(() => null);

  return (
    <>
      <div className="flex flex-col gap-2">
        <p className="text-meta font-bold uppercase text-navy">{t("profile.label")}</p>
        <h1 className="font-heading text-section text-navy">
          {profile.firstName} {profile.lastName}
        </h1>
        {firstPage && <p className="text-lead text-muted">{t("profile.count", { count: firstPage.totalItems })}</p>}
      </div>
      {firstPage ? (
        <CardList params={query} firstPage={firstPage} emptyText={t("profile.empty")} />
      ) : (
        <StateMessage state="error" text={t("states.error")} />
      )}
    </>
  );
}

export default function ProfilePage({ params }: PageProps<"/[locale]/u/[code]">) {
  const t = useTranslations("states");

  return (
    <main className="mx-auto flex max-w-360 flex-col gap-8 px-4 py-12 lg:px-20">
      <Suspense fallback={<StateMessage state="loading" text={t("loading")} />}>
        <Content params={params} />
      </Suspense>
    </main>
  );
}
