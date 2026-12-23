import { useTranslations } from "next-intl";
import { LoginForm } from "@/components/admin/LoginForm";

export default function LoginPage() {
  const t = useTranslations("admin");

  return (
    <div className="mx-auto flex max-w-sm flex-col gap-6">
      <h1 className="font-heading text-section text-navy">{t("loginTitle")}</h1>
      <p className="text-meta text-muted">{t("testNote")}</p>
      <LoginForm />
    </div>
  );
}
