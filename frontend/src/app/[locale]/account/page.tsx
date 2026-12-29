import type { Metadata } from "next";
import { useTranslations } from "next-intl";
import { getLocale, getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { Suspense } from "react";
import { getMe } from "@/api/auth/me";
import { AuthPanel } from "@/components/auth/AuthPanel";
import { LogoutButton } from "@/components/auth/LogoutButton";
import { RequestAgainForm } from "@/components/auth/RequestAgainForm";
import { RoleRights } from "@/components/auth/RoleRights";
import { StateMessage } from "@/components/ui/StateMessage";
import { Link, redirect } from "@/i18n/navigation";

export const metadata: Metadata = { robots: { index: false, follow: false } };

async function Account() {
  await connection();
  const t = await getTranslations("auth");
  const profile = await getTranslations("profile");
  const me = await getMe().catch(() => "error" as const);

  if (me === "error") return <StateMessage state="error" text={t("errors.failed")} />;
  if (!me) return redirect({ href: "/login", locale: await getLocale() });

  return (
    <div className="flex flex-col items-start gap-4">
      <div className="text-body text-ink">
        <p className="font-bold">
          {me.firstName} {me.lastName}
        </p>
        <p>{me.email}</p>
        <p>{t(`roles.${me.role}`)}</p>
      </div>
      <p className="text-lead text-navy">{t(`states.${me.state}`)}</p>
      {me.state === "REJECTED" || me.state === "REVOKED" ? (
        <RequestAgainForm lastRole={me.role} />
      ) : (
        <RoleRights role={me.role} />
      )}
      {me.state === "ACTIVE" && (
        <Link href={`/u/${me.profileCode}`} className="text-meta text-navy underline">
          {profile("mine")}
        </Link>
      )}
      {me.state === "ACTIVE" && (
        <Link href={me.role === "ADMIN" ? "/admin" : "/panel"} className="text-meta text-navy underline">
          {t(me.role === "ADMIN" ? "toPanel" : "toMyMaterials")}
        </Link>
      )}
      <LogoutButton />
    </div>
  );
}

export default function AccountPage() {
  const t = useTranslations("auth");
  const states = useTranslations("states");

  return (
    <AuthPanel title={t("accountTitle")}>
      <Suspense fallback={<StateMessage state="loading" text={states("loading")} />}>
        <Account />
      </Suspense>
    </AuthPanel>
  );
}
