"use client";

import { useTranslations } from "next-intl";
import { useSearchParams } from "next/navigation";
import { FormAlert } from "./FormAlert";

// Google-იდან დაბრუნებისას: სხვა დომენის ან დაუდასტურებელი მეილი, ან სხვა შეცდომა.
export function GoogleError() {
  const t = useTranslations("auth.errors");
  const reason = useSearchParams().get("google");
  if (reason !== "domain" && reason !== "failed") return null;
  return <FormAlert message={t(reason === "domain" ? "googleDomain" : "googleFailed")} />;
}
