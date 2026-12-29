import { getLocale, getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { Suspense, type ReactNode } from "react";
import { getMe } from "@/api/auth/me";
import { StateMessage } from "@/components/ui/StateMessage";
import { redirect } from "@/i18n/navigation";

type Props = { adminOnly?: boolean; children: ReactNode };

async function Check({ adminOnly, children }: Props) {
  await connection();
  const me = await getMe().catch(() => "error" as const);

  if (me === "error") {
    const t = await getTranslations("admin");
    return <StateMessage state="error" text={t("failed")} />;
  }
  if (!me) return redirect({ href: "/login", locale: await getLocale() });
  if (me.state !== "ACTIVE" || (adminOnly && me.role !== "ADMIN")) return redirect({ href: "/account", locale: await getLocale() });
  return children;
}

// შიგთავსი მხოლოდ დამტკიცებული როლის მქონეს ჩანს, adminOnly-ით კი მხოლოდ ადმინს. მონაცემს ბექი ცალკე ამოწმებს ყოველ მოთხოვნაზე.
export async function RoleGuard({ adminOnly, children }: Props) {
  const t = await getTranslations("states");
  return (
    <Suspense fallback={<StateMessage state="loading" text={t("loading")} />}>
      <Check adminOnly={adminOnly}>{children}</Check>
    </Suspense>
  );
}
