import type { Metadata } from "next";
import { useTranslations } from "next-intl";
import { AuthPanel } from "@/components/auth/AuthPanel";
import { LoginForm } from "@/components/auth/LoginForm";

export const metadata: Metadata = { robots: { index: false, follow: false } };

export default function LoginPage() {
  const t = useTranslations("auth");

  return (
    <AuthPanel title={t("loginTitle")}>
      <LoginForm />
    </AuthPanel>
  );
}
