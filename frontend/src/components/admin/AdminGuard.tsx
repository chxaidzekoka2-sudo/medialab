import { getLocale, getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { Suspense, type ReactNode } from "react";
import { getMe } from "@/api/auth/me";
import { StateMessage } from "@/components/ui/StateMessage";
import { redirect } from "@/i18n/navigation";

async function Check({ children }: { children: ReactNode }) {
  await connection();
  const me = await getMe().catch(() => "error" as const);

  if (me === "error") {
    const t = await getTranslations("admin");
    return <StateMessage state="error" text={t("failed")} />;
  }
  if (!me) return redirect({ href: "/login", locale: await getLocale() });
  if (me.role !== "ADMIN" || me.state !== "ACTIVE") return redirect({ href: "/account", locale: await getLocale() });
  return children;
}

// შიგთავსი მხოლოდ აქტიურ ადმინს ჩანს. მონაცემს ბექი ცალკე ამოწმებს ყოველ მოთხოვნაზე.
export async function AdminGuard({ children }: { children: ReactNode }) {
  const t = await getTranslations("states");
  return (
    <Suspense fallback={<StateMessage state="loading" text={t("loading")} />}>
      <Check>{children}</Check>
    </Suspense>
  );
}
