"use client";

import CloseIcon from '@mui/icons-material/Close';
import MenuIcon from '@mui/icons-material/Menu';
import { useTranslations } from "next-intl";
import { useState } from "react";
import { useActiveSection } from "./activeSection";
import { LanguageSwitch } from "./LanguageSwitch";
import { sectionCodes } from "@/api/materials/types";
import { sectionLinks } from "@/components/material/sectionLinks";
import { Link, usePathname } from "@/i18n/navigation";

const pageLinks = [
  { href: "/news", key: "news" },
  { href: "/about", key: "about" },
  { href: "/contact", key: "contact" },
] as const;

// ხაზი პუნქტის მარცხნივ.
const divided = "lg:relative lg:pl-4 xl:pl-7 lg:before:absolute lg:before:inset-y-3.5 lg:before:left-0 lg:before:w-px lg:before:bg-line";

export function MainMenu() {
  const t = useTranslations();
  const pathname = usePathname();
  const [open, setOpen] = useState(false);

  const activeSection = useActiveSection();

  const item = (href: string, inside = false) => ({
    href,
    onClick: () => setOpen(false),
    "aria-current": pathname === href ? ("page" as const) : inside ? true : undefined,
    className: `flex flex-col justify-center border-b-2 py-2 lg:h-14 lg:py-0 ${
      pathname === href || inside ? "border-gold text-navy" : "border-transparent hover:text-navy"
    }`,
  });

  // ტელეფონის მენიუ დიზაინში არ არის: ერთი ღილაკით იხსნება (BRD).
  return (
    <nav aria-label={t("header.menu")} className="lg:pb-0">
      <button
        type="button"
        onClick={() => setOpen(!open)}
        aria-expanded={open}
        aria-label={open ? t("header.closeMenu") : t("header.openMenu")}
        className="absolute top-6 right-1.5 flex size-11 cursor-pointer items-center justify-center text-navy lg:hidden"
      >
        {open ? <CloseIcon /> : <MenuIcon />}
      </button>
      <ul className={`${open ? "flex" : "hidden"} flex-col pb-3 lg:flex lg:flex-row lg:flex-wrap lg:items-center lg:gap-x-4 lg:pb-0 xl:gap-x-7`}>
        <li className="lg:relative lg:pr-4 xl:pr-7 lg:after:absolute lg:after:inset-y-3.5 lg:after:right-0 lg:after:w-px lg:after:bg-line">
          <Link {...item("/")}>
            <span className="text-body font-bold">{t("nav.home")}</span>
          </Link>
        </li>
        {sectionCodes.map((code) => (
          // SEU Stories დანარჩენი ოთხისგან ხაზით არის გამიჯნული.
          <li key={code} className={code === "STORIES" ? divided : undefined}>
            <Link {...item(sectionLinks[code].href, activeSection === code)}>
              <span className="text-body leading-5 font-semibold">{sectionLinks[code].brand}</span>
              <span className="text-eyebrow text-muted">{t(`sections.${code}.name`)}</span>
            </Link>
          </li>
        ))}
        {pageLinks.map((page, index) => (
          <li key={page.href} className={index === 0 ? divided : undefined}>
            <Link {...item(page.href)}>
              <span className="text-body font-semibold">{t(`nav.${page.key}`)}</span>
            </Link>
          </li>
        ))}
        <li className="pt-3 lg:hidden">
          <LanguageSwitch />
        </li>
      </ul>
    </nav>
  );
}
