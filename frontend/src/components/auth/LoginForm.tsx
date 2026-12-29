"use client";

import { useTranslations } from "next-intl";
import { useRef, useState, type FormEvent } from "react";
import { useLogin } from "@/api/auth/login";
import { loginSchema, type Me } from "@/api/auth/types";
import { Button } from "@/components/ui/Button";
import { TextField } from "@/components/ui/TextField";
import { Link, useRouter } from "@/i18n/navigation";
import { FormAlert } from "./FormAlert";
import { useAuthError } from "./useAuthError";

export function LoginForm() {
  const t = useTranslations("auth");
  const router = useRouter();
  const errorText = useAuthError();
  const [empty, setEmpty] = useState(false);
  const form = useRef<HTMLFormElement>(null);
  const { mutate, isPending, error, reset } = useLogin();

  function done(me: Me) {
    form.current?.reset();
    reset();
    if (me.state !== "ACTIVE") router.replace("/account");
    else router.replace(me.role === "ADMIN" ? "/admin" : "/panel");
  }

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const input = loginSchema.safeParse(Object.fromEntries(new FormData(event.currentTarget)));
    setEmpty(!input.success);
    if (input.success) mutate(input.data, { onSuccess: done });
  }

  return (
    <form ref={form} onSubmit={onSubmit} noValidate className="flex flex-col gap-4">
      <TextField name="email" type="email" label={t("email")} autoComplete="username" />
      <TextField name="password" type="password" label={t("password")} autoComplete="current-password" />
      <FormAlert message={empty ? t("errors.fill") : errorText(error)} />
      <Button type="submit" disabled={isPending}>
        {t("signIn")}
      </Button>
      <div className="flex flex-wrap justify-between gap-2 text-meta">
        <Link href="/register" className="text-navy underline">
          {t("toRegister")}
        </Link>
        <Link href="/forgot" className="text-navy underline">
          {t("toForgot")}
        </Link>
      </div>
    </form>
  );
}
