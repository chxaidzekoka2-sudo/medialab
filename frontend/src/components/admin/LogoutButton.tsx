"use client";

import { useTranslations } from "next-intl";
import { useLogout } from "@/api/auth/logout";
import { Button } from "@/components/ui/Button";
import { useRouter } from "@/i18n/navigation";

export function LogoutButton() {
  const t = useTranslations("admin");
  const router = useRouter();
  const { mutate, isPending, isError, reset } = useLogout();

  function done() {
    reset();
    router.replace("/admin/login");
  }

  return (
    <div className="flex flex-col items-end gap-1">
      <Button onClick={() => mutate(undefined, { onSuccess: done })} disabled={isPending}>
        {t("signOut")}
      </Button>
      {isError && (
        <p role="alert" className="text-meta font-bold text-ink">
          {t("failed")}
        </p>
      )}
    </div>
  );
}
