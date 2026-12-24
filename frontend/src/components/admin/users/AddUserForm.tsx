"use client";

import { useTranslations } from "next-intl";
import { useEffect, useRef, useState, type FormEvent } from "react";
import { roles } from "@/api/auth/types";
import { useAddUser } from "@/api/users/add";
import { addUserSchema } from "@/api/users/types";
import { FormAlert } from "@/components/auth/FormAlert";
import { useAuthError } from "@/components/auth/useAuthError";
import { Button } from "@/components/ui/Button";
import { InfoTip } from "@/components/ui/InfoTip";
import { SelectField } from "@/components/ui/SelectField";
import { TextField } from "@/components/ui/TextField";

export function AddUserForm() {
  const t = useTranslations();
  const errorText = useAuthError();
  const form = useRef<HTMLFormElement>(null);
  const [empty, setEmpty] = useState(false);
  const { mutate, isPending, isSuccess, variables, error, reset } = useAddUser();

  // გვერდის დატოვებისას ძველი შედეგი იშლება: Next გვერდის მდგომარეობას ინახავს.
  useEffect(() => () => reset(), [reset]);

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const input = addUserSchema.safeParse(Object.fromEntries(new FormData(event.currentTarget)));
    setEmpty(!input.success);
    if (input.success) mutate(input.data, { onSuccess: () => form.current?.reset() });
    else reset();
  }

  return (
    <form ref={form} onSubmit={onSubmit} noValidate className="flex max-w-md flex-col gap-4">
      <TextField name="firstName" label={t("auth.firstName")} autoComplete="off" maxLength={100} />
      <TextField name="lastName" label={t("auth.lastName")} autoComplete="off" maxLength={100} />
      <TextField
        name="email"
        type="email"
        label={t("auth.email")}
        autoComplete="off"
        hint={<InfoTip label={t("auth.emailInfoLabel")} text={t("auth.emailInfo")} />}
      />
      <SelectField
        name="role"
        label={t("auth.role")}
        options={roles.map((value) => ({ value, label: t(`auth.roles.${value}`) }))}
      />
      <FormAlert message={empty ? t("auth.errors.fill") : errorText(error)} />
      {isSuccess && (
        <p role="status" className="text-body text-ink">
          {t("admin.users.added", { email: variables.email })}
        </p>
      )}
      <Button type="submit" disabled={isPending}>
        {t("admin.users.add")}
      </Button>
    </form>
  );
}
