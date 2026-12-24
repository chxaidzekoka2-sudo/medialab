import type { Metadata } from "next";
import { useTranslations } from "next-intl";
import { Suspense } from "react";
import { AuthPanel } from "@/components/auth/AuthPanel";
import { TokenPasswordForm } from "@/components/auth/TokenPasswordForm";
import { StateMessage } from "@/components/ui/StateMessage";

export const metadata: Metadata = { robots: { index: false, follow: false }, referrer: "no-referrer" };

export default function ResetPage() {
  const t = useTranslations("auth");
  const states = useTranslations("states");

  return (
    <AuthPanel title={t("resetTitle")}>
      <Suspense fallback={<StateMessage state="loading" text={states("loading")} />}>
        <TokenPasswordForm mode="reset" />
      </Suspense>
    </AuthPanel>
  );
}
