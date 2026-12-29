"use client";

import { useTranslations } from "next-intl";
import { useState, type FormEvent } from "react";
import { roles, type Role } from "@/api/auth/types";
import { useRequestRoleAgain } from "@/api/role-requests/request-again";
import { Button } from "@/components/ui/Button";
import { SelectField } from "@/components/ui/SelectField";
import { useRouter } from "@/i18n/navigation";
import { FormAlert } from "./FormAlert";
import { RoleRights } from "./RoleRights";
import { useAuthError } from "./useAuthError";

// უარყოფილი ან გაუქმებული მომხმარებლისთვის.
export function RequestAgainForm({ lastRole }: { lastRole: Role }) {
  const t = useTranslations("auth");
  const router = useRouter();
  const errorText = useAuthError();
  const [role, setRole] = useState(lastRole);
  const { mutate, isPending, error } = useRequestRoleAgain();

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    // გვერდი შეცდომისასაც ახლდება: მდგომარეობა ამასობაში ადმინს შეიძლება შეეცვალა.
    mutate(role, { onSettled: () => router.refresh() });
  }

  return (
    <form onSubmit={onSubmit} className="flex w-full flex-col gap-4">
      <p className="text-body text-ink">{t("requestAgainHint")}</p>
      <SelectField
        label={t("role")}
        value={role}
        onChange={(event) => setRole(event.target.value as Role)}
        options={roles.map((value) => ({ value, label: t(`roles.${value}`) }))}
      />
      <RoleRights role={role} />
      <FormAlert message={errorText(error)} />
      <Button type="submit" disabled={isPending}>
        {t("requestAgain")}
      </Button>
    </form>
  );
}
