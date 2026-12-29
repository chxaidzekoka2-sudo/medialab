"use client";

import { useSearchParams } from "next/navigation";
import { useLocale, useTranslations } from "next-intl";
import { Fragment } from "react";
import { Link, usePathname } from "@/i18n/navigation";
import { routing } from "@/i18n/routing";
import { slidingLineClass, useSlidingLine } from "./useSlidingLine";

const labels = { ge: "ქარ", en: "ENG" } as const;
// ენის შეცვლისას ზედა ზოლი თავიდან იტვირთება; ხაზმა უნდა იცოდეს, საიდან გადაცუროს.
const FROM_KEY = "language-line-from";

export function LanguageSwitch() {
  const t = useTranslations("header");
  const current = useLocale();
  const pathname = usePathname();
  const query = Object.fromEntries(useSearchParams());
  // ახალი ენის ზედა ზოლში ხაზი წინა ენიდან გადაცურავს.
  // ენის ღილაკი ორჯერ არის (კომპიუტერის ზოლი და ტელეფონის მენიუ): წინა ენას ხილული იღებს.
  const { containerRef, lineRef } = useSlidingLine<HTMLElement>(current, (nav) => {
    if (nav.offsetWidth === 0) return null;
    const from = sessionStorage.getItem(FROM_KEY);
    sessionStorage.removeItem(FROM_KEY);
    return from && from !== current ? nav.querySelector<HTMLElement>(`[data-locale="${from}"]`) : null;
  });

  return (
    <nav ref={containerRef} aria-label={t("language")} className="relative flex items-center gap-2 text-meta font-bold">
      {routing.locales.map((locale, index) => (
        <Fragment key={locale}>
          {index > 0 && <span className="text-muted">/</span>}
          <Link
            href={{ pathname, query }}
            locale={locale}
            onClick={() => {
              if (locale !== current) sessionStorage.setItem(FROM_KEY, current);
            }}
            data-locale={locale}
            data-selected={locale === current}
            aria-current={locale === current ? "true" : undefined}
            className={`border-b-2 border-transparent px-2 py-2 transition-colors duration-300 ${
              locale === current ? "text-navy" : "text-muted"
            }`}
          >
            {labels[locale]}
          </Link>
        </Fragment>
      ))}
      <span ref={lineRef} aria-hidden className={slidingLineClass} />
    </nav>
  );
}
