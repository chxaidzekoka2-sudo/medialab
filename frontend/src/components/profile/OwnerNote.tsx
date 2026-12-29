import { useTranslations } from "next-intl";
import { Link } from "@/i18n/navigation";

// მხოლოდ პროფილის პატრონს უჩანს: დაუდასტურებელი მასალა საჯარო გვერდზე არ ჩნდება.
export function OwnerNote() {
  const t = useTranslations();
  return (
    <div className="max-w-3xl rounded-base bg-surface p-4 text-body text-ink">
      <p>{t("profile.ownerNote")}</p>
      <Link href="/panel" className="mt-2 inline-block font-bold text-navy underline">
        {t("panel.title")}
      </Link>
    </div>
  );
}
