"use client";

import CloseIcon from '@mui/icons-material/Close';
import MenuIcon from '@mui/icons-material/Menu';
import { useTranslations } from "next-intl";
import { useState } from "react";
import { useActiveSection } from "./activeSection";
import { LanguageSwitch } from "./LanguageSwitch";
import { sectionCodes } from "@/api/materials/types";
import { Link, usePathname } from "@/i18n/navigation";

const sectionLinks = {
  PRINT_MEDIA: { href: "/print-media", brand: "SEU Print Media" },
  ON_AIR: { href: "/on-air", brand: "SEU On Air" },
  TV: { href: "/tv", brand: "SEU TV" },
  FRAME: { href: "/frame", brand: "SEU Frame" },
} as const;

const pageLinks = [
  { href: "/news", key: "news" },
  { href: "/about", key: "about" },
  { href: "/contact", key: "contact" },
] as const;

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
      <ul className={`${open ? "flex" : "hidden"} flex-col pb-3 lg:flex lg:flex-row lg:items-center lg:gap-7 lg:pb-0`}>
        <li className="lg:relative lg:pr-7 lg:after:absolute lg:after:inset-y-3.5 lg:after:right-0 lg:after:w-px lg:after:bg-line">
          <Link {...item("/")}>
            <span className="text-body font-bold">{t("nav.home")}</span>
          </Link>
        </li>
        {sectionCodes.map((code) => (
          <li key={code}>
            <Link {...item(sectionLinks[code].href, activeSection === code)}>
              <span className="text-body leading-5 font-semibold">{sectionLinks[code].brand}</span>
              <span className="text-eyebrow text-muted">{t(`sections.${code}.name`)}</span>
            </Link>
          </li>
        ))}
        {/* SEU Stories დანარჩენი განყოფილებებისგან გამიჯნულია და საკუთარი პუნქტი აქვს (BRD 6). */}
        <li className="lg:relative lg:pl-7 lg:before:absolute lg:before:inset-y-3.5 lg:before:left-0 lg:before:w-px lg:before:bg-line">
          <Link {...item("/stories", activeSection === "STORIES")}>
            <span className="text-body leading-5 font-semibold">SEU Stories</span>
            <span className="text-eyebrow text-muted">{t("sections.STORIES.name")}</span>
          </Link>
        </li>
        {pageLinks.map((page, index) => (
          <li key={page.href} className={index === 0 ? "lg:relative lg:pl-7 lg:before:absolute lg:before:inset-y-3.5 lg:before:left-0 lg:before:w-px lg:before:bg-line" : undefined}>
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
