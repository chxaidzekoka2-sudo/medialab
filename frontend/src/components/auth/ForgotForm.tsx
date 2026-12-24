"use client";

import { useTranslations } from "next-intl";
import { useState, type FormEvent } from "react";
import { useForgotPassword } from "@/api/auth/forgot";
import { forgotSchema } from "@/api/auth/types";
import { Button } from "@/components/ui/Button";
import { TextField } from "@/components/ui/TextField";
import { Link } from "@/i18n/navigation";
import { FormAlert } from "./FormAlert";
import { useAuthError } from "./useAuthError";

export function ForgotForm() {
  const t = useTranslations("auth");
  const errorText = useAuthError();
  const [empty, setEmpty] = useState(false);
  const { mutate, isPending, isSuccess, error, reset } = useForgotPassword();

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const input = forgotSchema.safeParse(Object.fromEntries(new FormData(event.currentTarget)));
    setEmpty(!input.success);
    if (input.success) mutate(input.data);
  }

  return (
    <form onSubmit={onSubmit} noValidate className="flex flex-col gap-4">
      {isSuccess ? (
        <p role="status" className="text-body text-ink">
          {t("forgotSent")}
        </p>
      ) : (
        <>
          <TextField name="email" type="email" label={t("email")} autoComplete="email" />
          <FormAlert message={empty ? t("errors.fill") : errorText(error)} />
          <Button type="submit" disabled={isPending}>
            {t("sendLink")}
          </Button>
        </>
      )}
      <Link href="/login" onClick={() => reset()} className="text-meta text-navy underline">
        {t("toLogin")}
      </Link>
    </form>
  );
}
