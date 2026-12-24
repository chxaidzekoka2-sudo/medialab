import type { Metadata } from "next";
import { useTranslations } from "next-intl";
import { getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { Suspense } from "react";
import { getGooglePending } from "@/api/auth/google-pending";
import { AuthPanel } from "@/components/auth/AuthPanel";
import { GoogleCompleteForm } from "@/components/auth/GoogleCompleteForm";
import { StateMessage } from "@/components/ui/StateMessage";
import { Link } from "@/i18n/navigation";

export const metadata: Metadata = { robots: { index: false, follow: false } };

async function Content() {
  await connection();
  const t = await getTranslations("auth");
  const pending = await getGooglePending().catch(() => "error" as const);
  if (pending === "error") return <StateMessage state="error" text={t("errors.failed")} />;
  if (!pending) {
    return (
      <div className="flex flex-col gap-4">
        <p className="text-body text-ink">{t("googleExpired")}</p>
        <Link href="/login" className="text-meta text-navy underline">
          {t("toLogin")}
        </Link>
      </div>
    );
  }
  return <GoogleCompleteForm pending={pending} />;
}

export default function GoogleRegisterPage() {
  const t = useTranslations("auth");
  const states = useTranslations("states");

  return (
    <AuthPanel title={t("googleTitle")}>
      <Suspense fallback={<StateMessage state="loading" text={states("loading")} />}>
        <Content />
      </Suspense>
    </AuthPanel>
  );
}
