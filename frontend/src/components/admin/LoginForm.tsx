"use client";

import { useTranslations } from "next-intl";
import { useState, type FormEvent } from "react";
import { useLogin } from "@/api/auth/login";
import { loginSchema } from "@/api/auth/types";
import { Button } from "@/components/ui/Button";
import { TextField } from "@/components/ui/TextField";
import { useRouter } from "@/i18n/navigation";
import { apiErrors } from "@/lib/api-client";

export function LoginForm() {
  const t = useTranslations("admin");
  const router = useRouter();
  const [empty, setEmpty] = useState(false);
  const { mutate, isPending, isSuccess, error } = useLogin(() => router.replace("/admin"));

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const input = loginSchema.safeParse(Object.fromEntries(new FormData(event.currentTarget)));
    setEmpty(!input.success);
    if (input.success) mutate(input.data);
  }

  const message = empty
    ? t("fill")
    : error && t(error.message === apiErrors.unauthorized ? "wrongCredentials" : "failed");

  return (
    <form onSubmit={onSubmit} noValidate className="flex flex-col gap-4">
      <TextField name="username" label={t("username")} autoComplete="username" />
      <TextField name="password" type="password" label={t("password")} autoComplete="current-password" />
      {message && (
        <p role="alert" className="text-meta font-bold text-ink">
          {message}
        </p>
      )}
      <Button type="submit" disabled={isPending || isSuccess}>
        {t("signIn")}
      </Button>
    </form>
  );
}
