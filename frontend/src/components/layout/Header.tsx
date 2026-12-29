import Image from "next/image";
import { useTranslations } from "next-intl";
import { Suspense } from "react";
import { Link } from "@/i18n/navigation";
import { LanguageSwitch } from "./LanguageSwitch";
import { MainMenuLoader } from "./MainMenuLoader";
import { SearchForm } from "./SearchForm";
import { ThemeToggle } from "./ThemeToggle";

export function Header() {
  const t = useTranslations("header");

  return (
    <header className="border-b border-line" style={{ viewTransitionName: "site-header" }}>
      <div className="relative mx-auto max-w-360 px-4 lg:px-20">
        <div className="flex flex-wrap items-center justify-between gap-4 py-5">
          <Link href="/" className="flex items-center gap-3 pr-12 lg:gap-5 lg:pr-0">
            {/* ლოგო SVG-ია (ოფიციალური სურათიდან გადახაზული); მუქ რეჟიმში ლურჯი ასოები თეთრია. */}
            <Image src="/seu-logo.svg" alt="SEU" width={72} height={44} preload className="dark:hidden" />
            <Image src="/seu-logo-dark.svg" alt="SEU" width={72} height={44} className="hidden dark:block" />
            <span className="border-l border-line pl-3 lg:pl-5">
              <span className="block font-heading text-body text-navy">{t("name")}</span>
              <span className="block text-meta text-muted">{t("tagline")}</span>
            </span>
          </Link>
          <div className="flex w-full items-center gap-4 lg:w-auto">
            <Suspense>
              <SearchForm />
            </Suspense>
            {/* ტელეფონზე ენა მენიუშია, ძებნის ველი მთელ სიგანეზეა. */}
            <div className="hidden items-center gap-2 lg:flex">
              <Suspense>
                <LanguageSwitch />
              </Suspense>
              <ThemeToggle />
            </div>
          </div>
        </div>
        <Suspense>
          <MainMenuLoader />
        </Suspense>
      </div>
    </header>
  );
}
