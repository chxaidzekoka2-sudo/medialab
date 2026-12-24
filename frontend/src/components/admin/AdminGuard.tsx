import { getLocale, getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { Suspense, type ReactNode } from "react";
import { getMe } from "@/api/auth/me";
import type { Me } from "@/api/auth/types";
import { StateMessage } from "@/components/ui/StateMessage";
import { redirect } from "@/i18n/navigation";

// admin: მხოლოდ ადმინი; reviewer: რედაქტორი და ადმინი; panel: ნებისმიერი დადასტურებული როლი (BRD 7).
export type PanelAccess = "admin" | "reviewer" | "panel";

const allowed: Record<PanelAccess, Me["role"][]> = {
  admin: ["ADMIN"],
  reviewer: ["ADMIN", "EDITOR"],
  panel: ["ADMIN", "EDITOR", "UPLOADER"],
};

async function Check({ children, allow }: { children: ReactNode; allow: PanelAccess }) {
  await connection();
  const me = await getMe().catch(() => "error" as const);

  if (me === "error") {
    const t = await getTranslations("admin");
    return <StateMessage state="error" text={t("failed")} />;
  }
  if (!me) return redirect({ href: "/login", locale: await getLocale() });
  if (!allowed[allow].includes(me.role) || me.state !== "ACTIVE") return redirect({ href: "/account", locale: await getLocale() });
  return children;
}

// შიგთავსი მხოლოდ შესაბამისი აქტიური როლით ჩანს. მონაცემს ბექი ცალკე ამოწმებს ყოველ მოთხოვნაზე.
export async function AdminGuard({ children, allow = "admin" }: { children: ReactNode; allow?: PanelAccess }) {
  const t = await getTranslations("states");
  return (
    <Suspense fallback={<StateMessage state="loading" text={t("loading")} />}>
      <Check allow={allow}>{children}</Check>
    </Suspense>
  );
}
