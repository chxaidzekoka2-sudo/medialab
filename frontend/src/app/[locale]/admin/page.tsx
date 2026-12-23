import { useTranslations } from "next-intl";
import { getLocale, getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { Suspense } from "react";
import { getMe } from "@/api/auth/me";
import { LogoutButton } from "@/components/admin/LogoutButton";
import { StateMessage } from "@/components/ui/StateMessage";
import { redirect } from "@/i18n/navigation";

async function Content() {
  await connection();
  const t = await getTranslations("admin");
  const me = await getMe().catch(() => "error" as const);

  if (me === "error") return <StateMessage state="error" text={t("failed")} />;
  if (!me) return redirect({ href: "/admin/login", locale: await getLocale() });

  return (
    <div className="flex flex-col gap-8">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1 className="font-heading text-section text-navy">{t("title")}</h1>
          <p className="text-lead text-muted">{t("signedInAs", { name: me.username })}</p>
        </div>
        <LogoutButton />
      </div>
      <StateMessage state="empty" text={t("noSections")} />
    </div>
  );
}

export default function AdminPage() {
  const t = useTranslations("states");

  return (
    <Suspense fallback={<StateMessage state="loading" text={t("loading")} />}>
      <Content />
    </Suspense>
  );
}
