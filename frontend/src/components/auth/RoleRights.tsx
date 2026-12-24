import { useTranslations } from "next-intl";
import type { Role } from "@/api/auth/types";

export function RoleRights({ role }: { role: Role }) {
  const t = useTranslations("auth.rights");
  return (
    <div className="rounded-base bg-surface p-4 text-meta text-ink">
      <p className="font-bold">{t("title")}</p>
      <p>{t(role)}</p>
    </div>
  );
}
