"use client";

import { useTranslations } from "next-intl";
import { useEffect } from "react";
import { createRoot, type Root } from "react-dom/client";
import { PlayerBar } from "./PlayerBar";

let root: Root | null = null;

// ზოლი გვერდების ხის გარეთ, ცალკე ფესვში იხატება: ენის გადართვა მთელ ხეს თავიდან ქმნის
// და შიგნით მყოფი ფლეერი გაჩერდებოდა. აქედან მხოლოდ არჩეული ენის წარწერები მიეწოდება.
export function PlayerHost() {
  const t = useTranslations("audio");

  useEffect(() => {
    if (!root) {
      const host = document.createElement("div");
      document.body.append(host);
      root = createRoot(host);
    }
    root.render(<PlayerBar labels={{ player: t("player"), play: t("play"), pause: t("pause"), seek: t("seek"), close: t("close") }} />);
  }, [t]);

  return null;
}
