import { getLocale, getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { Suspense, type ReactNode } from "react";
import { getMe } from "@/api/auth/me";
import type { Role } from "@/api/auth/types";
import { StateMessage } from "@/components/ui/StateMessage";
import { redirect } from "@/i18n/navigation";

type Props = { roles?: Role[]; children: ReactNode };

async function Check({ roles, children }: Props) {
  await connection();
  const me = await getMe().catch(() => "error" as const);

  if (me === "error") {
    const t = await getTranslations("admin");
    return <StateMessage state="error" text={t("failed")} />;
  }
  if (!me) return redirect({ href: "/login", locale: await getLocale() });
  if (me.state !== "ACTIVE" || (roles && !roles.includes(me.role))) return redirect({ href: "/account", locale: await getLocale() });
  return children;
}

// შიგთავსი მხოლოდ დამტკიცებული როლის მქონეს ჩანს, roles-ით კი მხოლოდ ჩამოთვლილ როლებს. მონაცემს ბექი ცალკე ამოწმებს ყოველ მოთხოვნაზე.
export async function RoleGuard({ roles, children }: Props) {
  const t = await getTranslations("states");
  return (
    <Suspense fallback={<StateMessage state="loading" text={t("loading")} />}>
      <Check roles={roles}>{children}</Check>
    </Suspense>
  );
}
