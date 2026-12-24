"use client";

import { useTranslations } from "next-intl";
import { apiErrors } from "@/lib/api-client";

// api-client-ის შეცდომას არჩეული ენის ტექსტად აქცევს.
export function useAuthError() {
  const t = useTranslations("auth.errors");
  const keys: Record<string, "credentials" | "invalid" | "domain" | "token" | "notConfirmed" | "tooMany"> = {
    [apiErrors.unauthorized]: "credentials",
    [apiErrors.invalid]: "invalid",
    [apiErrors.emailDomain]: "domain",
    [apiErrors.invalidToken]: "token",
    [apiErrors.notConfirmed]: "notConfirmed",
    [apiErrors.tooMany]: "tooMany",
  };
  return (error: Error | null) => (error ? t(keys[error.message] ?? "failed") : null);
}
