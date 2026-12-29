import type { Metadata } from "next";
import { useTranslations } from "next-intl";
import { Suspense } from "react";
import { AuthPanel } from "@/components/auth/AuthPanel";
import { DocumentLinks } from "@/components/documents/DocumentLinks";
import { RegisterForm } from "@/components/auth/RegisterForm";

export const metadata: Metadata = { robots: { index: false, follow: false } };

export default function RegisterPage() {
  const t = useTranslations("auth");

  return (
    <AuthPanel title={t("registerTitle")}>
      <RegisterForm
        documents={
          <Suspense>
            <DocumentLinks />
          </Suspense>
        }
      />
    </AuthPanel>
  );
}
