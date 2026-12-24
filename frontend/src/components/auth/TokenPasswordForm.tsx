"use client";

import { useTranslations } from "next-intl";
import { useSearchParams } from "next/navigation";
import { useState, type FormEvent } from "react";
import { useConfirmEmail } from "@/api/auth/confirm";
import { useResetPassword } from "@/api/auth/reset";
import { confirmSchema, resetSchema } from "@/api/auth/types";
import { Button } from "@/components/ui/Button";
import { TextField } from "@/components/ui/TextField";
import { Link } from "@/i18n/navigation";
import { FormAlert } from "./FormAlert";
import { useAuthError } from "./useAuthError";

// მეილის ბმულის გვერდი: რეგისტრაციის დადასტურება ან ახალი პაროლი.
export function TokenPasswordForm({ mode }: { mode: "confirm" | "reset" }) {
  const t = useTranslations("auth");
  const token = useSearchParams().get("token") ?? "";
  const errorText = useAuthError();
  const [invalid, setInvalid] = useState(false);
  const confirm = useConfirmEmail();
  const resetPassword = useResetPassword();
  const { mutate, isPending, isSuccess, error } = mode === "confirm" ? confirm : resetPassword;

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const schema = mode === "confirm" ? confirmSchema : resetSchema;
    const input = schema.safeParse({ token, password: new FormData(event.currentTarget).get("password") });
    setInvalid(!input.success);
    if (input.success) mutate(input.data);
  }

  if (!token) return <FormAlert message={t("errors.token")} />;

  if (isSuccess) {
    return (
      <div className="flex flex-col gap-4">
        <p role="status" className="text-body text-ink">
          {t(mode === "confirm" ? "confirmed" : "resetDone")}
        </p>
        <Link href="/login" className="text-meta text-navy underline">
          {t("toLogin")}
        </Link>
      </div>
    );
  }

  return (
    <form onSubmit={onSubmit} noValidate className="flex flex-col gap-4">
      <p className="text-meta text-muted">{t(mode === "confirm" ? "confirmHint" : "resetHint")}</p>
      <TextField
        name="password"
        type="password"
        label={t(mode === "confirm" ? "password" : "newPassword")}
        autoComplete={mode === "confirm" ? "current-password" : "new-password"}
      />
      <FormAlert
        message={invalid ? t(mode === "confirm" ? "errors.fill" : "errors.shortPassword") : errorText(error)}
      />
      <Button type="submit" disabled={isPending}>
        {t(mode === "confirm" ? "confirm" : "savePassword")}
      </Button>
    </form>
  );
}
