import { useTranslations } from "next-intl";
import { apiErrors } from "@/lib/api-client";

// მოქმედების შეცდომა ღილაკების ქვეშ.
export function ActionError({ error }: { error: Error | null }) {
  const t = useTranslations("admin");
  if (!error) return null;
  const text =
    error.message === apiErrors.incomplete
      ? t("actions.incomplete")
      : error.message === apiErrors.conflict
        ? t("conflict")
        : error.message === apiErrors.forbidden
          ? t("forbidden")
          : t("failed");
  return (
    <p role="alert" className="text-meta font-bold text-ink">
      {text}
    </p>
  );
}
