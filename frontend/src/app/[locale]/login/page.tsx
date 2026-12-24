import type { Metadata } from "next";
import { useTranslations } from "next-intl";
import { Suspense } from "react";
import { AuthPanel } from "@/components/auth/AuthPanel";
import { GoogleOption } from "@/components/auth/GoogleOption";
import { GoogleError } from "@/components/auth/GoogleError";
import { LoginForm } from "@/components/auth/LoginForm";

export const metadata: Metadata = { robots: { index: false, follow: false } };

export default function LoginPage() {
  const t = useTranslations("auth");

  return (
    <AuthPanel title={t("loginTitle")}>
      <Suspense>
        <GoogleOption />
      </Suspense>
      <Suspense>
        <GoogleError />
      </Suspense>
      <LoginForm />
    </AuthPanel>
  );
}
