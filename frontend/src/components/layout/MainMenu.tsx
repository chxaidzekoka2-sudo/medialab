"use client";

import CloseIcon from '@mui/icons-material/Close';
import MenuIcon from '@mui/icons-material/Menu';
import { useTranslations } from "next-intl";
import { useLayoutEffect, useRef, useState } from "react";
import { useActiveSection } from "./activeSection";
import { LanguageSwitch } from "./LanguageSwitch";
import { ThemeToggle } from "./ThemeToggle";
import type { SectionView } from "@/components/section/sectionInfo";
import { Link, usePathname } from "@/i18n/navigation";


const pageLinks = [
  { href: "/news", key: "news" },
  { href: "/about", key: "about" },
  { href: "/contact", key: "contact" },
] as const;

// sections: ოთხი განყოფილება და SEU Stories, სახელები ბაზიდან (MainMenuLoader).
export function MainMenu({ sections, stories }: { sections: SectionView[]; stories: SectionView }) {
  const t = useTranslations();
  const pathname = usePathname();
  const [open, setOpen] = useState(false);

  const activeSection = useActiveSection();
  // დაჭერისთანავე მონიშნული პუნქტი იცვლება, გვერდის ჩატვირთვას არ ელოდება.
  const [pending, setPending] = useState<string | null>(null);
  const [seenPath, setSeenPath] = useState(pathname);
  if (seenPath !== pathname) {
    setSeenPath(pathname);
    setPending(null);
  }

  const ulRef = useRef<HTMLUListElement>(null);
  const barRef = useRef<HTMLSpanElement>(null);
  const selectedKey = pending ?? `${pathname}|${activeSection ?? ""}`;

  // კომპიუტერზე ოქროსფერი ხაზი ერთია და მონიშნულ პუნქტზე გადაცურავს.
  useLayoutEffect(() => {
    const ul = ulRef.current;
    const bar = barRef.current;
    if (!ul || !bar) return;
    const place = () => {
      const link = ul.querySelector<HTMLElement>('[data-selected="true"]');
      if (!link) {
        bar.style.opacity = "0";
        return;
      }
      if (link.offsetWidth === 0) return; // მენიუ ჯერ არ ჩანს
      const left = link.getBoundingClientRect().left - ul.getBoundingClientRect().left;
      bar.style.opacity = "1";
      bar.style.width = `${link.offsetWidth}px`;
      bar.style.transform = `translateX(${left}px)`;
      // პირველად ადგილზე დგება გადაცურების გარეშე, შემდეგ კი გადაცურავს.
      if (!bar.dataset.ready) requestAnimationFrame(() => (bar.dataset.ready = "true"));
    };
    place();
    const observer = new ResizeObserver(place);
    observer.observe(ul);
    return () => observer.disconnect();
  }, [selectedKey, sections]);

  const item = (href: string, inside = false) => {
    const selected = pending !== null ? pending === href : pathname === href || inside;
    return {
      href,
      onClick: () => {
        setOpen(false);
        setPending(href);
      },
      "data-selected": selected,
      "aria-current": pathname === href ? ("page" as const) : inside ? true : undefined,
      className: `flex flex-col justify-center border-b-2 py-2 transition-colors duration-300 lg:h-14 lg:border-transparent lg:py-0 ${
        selected ? "border-gold text-selected" : "border-transparent hover:text-navy"
      }`,
    };
  };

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
      <ul
        ref={ulRef}
        className={`${open ? "flex" : "hidden"} flex-col pb-3 lg:relative lg:flex lg:flex-row lg:items-center lg:gap-7 lg:pb-0`}
      >
        <li className="lg:relative lg:pr-7 lg:after:absolute lg:after:inset-y-3.5 lg:after:right-0 lg:after:w-px lg:after:bg-line">
          <Link {...item("/")}>
            <span className="text-body font-bold">{t("nav.home")}</span>
          </Link>
        </li>
        {sections.map((section) => (
          <li key={section.code}>
            <Link {...item(section.href, activeSection === section.code)}>
              <span className="text-body leading-5 font-semibold">{section.brand}</span>
              <span className="text-eyebrow text-muted">{section.name}</span>
            </Link>
          </li>
        ))}
        {/* SEU Stories დანარჩენი განყოფილებებისგან გამიჯნულია და საკუთარი პუნქტი აქვს (BRD 6). */}
        <li className="lg:relative lg:pl-7 lg:before:absolute lg:before:inset-y-3.5 lg:before:left-0 lg:before:w-px lg:before:bg-line">
          <Link {...item(stories.href, activeSection === "STORIES")}>
            <span className="text-body leading-5 font-semibold">{stories.brand}</span>
            <span className="text-eyebrow text-muted">{stories.name}</span>
          </Link>
        </li>
        {pageLinks.map((page, index) => (
          <li key={page.href} className={index === 0 ? "lg:relative lg:pl-7 lg:before:absolute lg:before:inset-y-3.5 lg:before:left-0 lg:before:w-px lg:before:bg-line" : undefined}>
            <Link {...item(page.href)}>
              <span className="text-body font-semibold">{t(`nav.${page.key}`)}</span>
            </Link>
          </li>
        ))}
        <li className="flex items-center justify-between pt-3 lg:hidden">
          <LanguageSwitch />
          <ThemeToggle />
        </li>
        <span
          ref={barRef}
          aria-hidden
          className="pointer-events-none absolute bottom-0 left-0 hidden h-0.5 bg-gold opacity-0 lg:block data-ready:transition-[transform,width,opacity] data-ready:duration-300 data-ready:ease-out motion-reduce:transition-none"
        />
      </ul>
    </nav>
  );
}
