"use client";

import { useSearchParams } from "next/navigation";
import { useLocale, useTranslations } from "next-intl";
import { Fragment } from "react";
import { Link, usePathname } from "@/i18n/navigation";
import { routing } from "@/i18n/routing";

const labels = { ge: "ქარ", en: "ENG" } as const;

export function LanguageSwitch() {
  const t = useTranslations("header");
  const current = useLocale();
  const pathname = usePathname();
  const query = Object.fromEntries(useSearchParams());

  return (
    <nav aria-label={t("language")} className="flex items-center gap-2 text-meta font-bold">
      {routing.locales.map((locale, index) => (
        <Fragment key={locale}>
          {index > 0 && <span className="text-muted">/</span>}
          <Link
            href={{ pathname, query }}
            locale={locale}
            aria-current={locale === current ? "true" : undefined}
            className={`border-b-2 px-2 py-2 ${
              locale === current ? "border-gold text-navy" : "border-transparent text-muted"
            }`}
          >
            {labels[locale]}
          </Link>
        </Fragment>
      ))}
    </nav>
  );
}
