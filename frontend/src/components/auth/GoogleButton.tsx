import { useTranslations } from "next-intl";
import { Button } from "@/components/ui/Button";

// სრული გადასვლა (ფორმა, არა Link): ბრაუზერი Google-ის გვერდზე მიდის და /api-ზე ბრუნდება.
export function GoogleButton() {
  const t = useTranslations("auth");

  return (
    <div className="flex flex-col gap-4">
      <form action="/api/oauth2/authorization/google" method="get" className="flex flex-col">
        <Button type="submit">{t("google")}</Button>
      </form>
      <p className="flex items-center gap-3 text-meta text-muted before:h-px before:flex-1 before:bg-line after:h-px after:flex-1 after:bg-line">
        {t("or")}
      </p>
    </div>
  );
}
