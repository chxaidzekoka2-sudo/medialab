import type { Metadata } from "next";
import { useTranslations } from "next-intl";
import { AuthPanel } from "@/components/auth/AuthPanel";
import { ForgotForm } from "@/components/auth/ForgotForm";

export const metadata: Metadata = { robots: { index: false, follow: false } };

export default function ForgotPage() {
  const t = useTranslations("auth");

  return (
    <AuthPanel title={t("forgotTitle")}>
      <ForgotForm />
    </AuthPanel>
  );
}
