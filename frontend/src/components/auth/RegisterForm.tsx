"use client";

import { useTranslations } from "next-intl";
import { useState, type FormEvent } from "react";
import { useRegister } from "@/api/auth/register";
import { registerSchema, roles, type Role } from "@/api/auth/types";
import { Button } from "@/components/ui/Button";
import { InfoTip } from "@/components/ui/InfoTip";
import { SelectField } from "@/components/ui/SelectField";
import { TextField } from "@/components/ui/TextField";
import { Link } from "@/i18n/navigation";
import { FormAlert } from "./FormAlert";
import { RoleRights } from "./RoleRights";
import { useAuthError } from "./useAuthError";

export function RegisterForm() {
  const t = useTranslations("auth");
  const docs = useTranslations("documents");
  const errorText = useAuthError();
  const [role, setRole] = useState<Role>("UPLOADER");
  const [problem, setProblem] = useState<"fill" | "shortPassword" | "rules" | null>(null);
  const { mutate, isPending, isSuccess, error, reset } = useRegister();

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const values = new FormData(event.currentTarget);
    const input = registerSchema.safeParse({
      ...Object.fromEntries(values),
      role,
      acceptRules: values.has("acceptRules"),
    });
    if (input.success) {
      setProblem(null);
      mutate(input.data);
      return;
    }
    const fields = input.error.issues.map((issue) => issue.path[0]);
    const password = String(values.get("password"));
    if (password && password.length < 8) setProblem("shortPassword");
    else if (fields.every((field) => field === "acceptRules")) setProblem("rules");
    else setProblem("fill");
  }

  if (isSuccess) {
    return (
      <div className="flex flex-col gap-4">
        <p role="status" className="text-body text-ink">
          {t("registered")}
        </p>
        <RoleRights role={role} />
        <p className="text-meta text-ink">
          {t("readDocuments")}{" "}
          <Link href="/documents/RULES" className="text-navy underline">
            {docs("RULES")}
          </Link>
          {" · "}
          <Link href="/documents/EDITORIAL_POLICY" className="text-navy underline">
            {docs("EDITORIAL_POLICY")}
          </Link>
        </p>
        <Link href="/login" onClick={() => reset()} className="text-meta text-navy underline">
          {t("toLogin")}
        </Link>
      </div>
    );
  }

  return (
    <form onSubmit={onSubmit} noValidate className="flex flex-col gap-4">
      <TextField name="firstName" label={t("firstName")} autoComplete="given-name" maxLength={100} />
      <TextField name="lastName" label={t("lastName")} autoComplete="family-name" maxLength={100} />
      <TextField
        name="email"
        type="email"
        label={t("email")}
        autoComplete="email"
        hint={<InfoTip label={t("emailInfoLabel")} text={t("emailInfo")} />}
      />
      <TextField name="password" type="password" label={t("newPassword")} autoComplete="new-password" />
      <SelectField
        label={t("role")}
        value={role}
        onChange={(event) => setRole(event.target.value as Role)}
        options={roles.map((value) => ({ value, label: t(`roles.${value}`) }))}
      />
      <RoleRights role={role} />
      <label className="flex items-start gap-2 text-meta text-ink">
        <input type="checkbox" name="acceptRules" className="mt-1 size-4 accent-navy" />
        <span>
          {t("acceptRules")}{" "}
          <Link href="/documents/RULES" target="_blank" rel="noopener" className="text-navy underline">
            {t("openRules")}
          </Link>
        </span>
      </label>
      <FormAlert message={problem ? t(`errors.${problem}`) : errorText(error)} />
      <Button type="submit" disabled={isPending}>
        {t("register")}
      </Button>
      <Link href="/login" className="text-meta text-navy underline">
        {t("toLogin")}
      </Link>
    </form>
  );
}
