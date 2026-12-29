"use client";

import DarkModeOutlinedIcon from '@mui/icons-material/DarkModeOutlined';
import LightModeOutlinedIcon from '@mui/icons-material/LightModeOutlined';
import { useTranslations } from "next-intl";
import { useSyncExternalStore } from "react";

type Theme = "light" | "dark";

// თემას <html data-theme>-ზე სვამს ThemeScript (პირველ დახატვამდე); აქ მხოლოდ იკითხება და იცვლება.
function subscribe(onChange: () => void) {
  const observer = new MutationObserver(onChange);
  observer.observe(document.documentElement, { attributes: true, attributeFilter: ["data-theme"] });
  return () => observer.disconnect();
}

const current = (): Theme => (document.documentElement.dataset.theme === "dark" ? "dark" : "light");

export function ThemeToggle() {
  const t = useTranslations("header");
  const theme = useSyncExternalStore<Theme>(subscribe, current, () => "light");
  const next: Theme = theme === "dark" ? "light" : "dark";

  function toggle() {
    document.documentElement.dataset.theme = next;
    try {
      localStorage.setItem("theme", next);
    } catch {
      // შენახვა შეუძლებელია (მაგ. პირადი რეჟიმი): თემა მხოლოდ ამ გვერდზე იცვლება.
    }
  }

  return (
    <button
      type="button"
      onClick={toggle}
      aria-label={t(next === "dark" ? "darkMode" : "lightMode")}
      title={t(next === "dark" ? "darkMode" : "lightMode")}
      className="flex size-11 cursor-pointer items-center justify-center rounded-base text-navy hover:bg-surface focus-visible:outline-2 focus-visible:outline-navy"
    >
      {theme === "dark" ? <LightModeOutlinedIcon /> : <DarkModeOutlinedIcon />}
    </button>
  );
}
