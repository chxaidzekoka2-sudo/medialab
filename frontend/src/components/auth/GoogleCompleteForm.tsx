"use client";

import { useTranslations } from "next-intl";
import { useState, type FormEvent } from "react";
import { useCompleteGoogle } from "@/api/auth/google-complete";
import { googleCompleteSchema, roles, type GooglePending, type Role } from "@/api/auth/types";
import { Button } from "@/components/ui/Button";
import { SelectField } from "@/components/ui/SelectField";
import { TextField } from "@/components/ui/TextField";
import { Link, useRouter } from "@/i18n/navigation";
import { FormAlert } from "./FormAlert";
import { RoleRights } from "./RoleRights";
import { useAuthError } from "./useAuthError";

// Google-ით პირველი შესვლა: როლის არჩევა და წესების მიღება. მეილი უკვე დადასტურებულია (TD-18.3).
export function GoogleCompleteForm({ pending }: { pending: GooglePending }) {
  const t = useTranslations("auth");
  const errorText = useAuthError();
  const router = useRouter();
  const [role, setRole] = useState<Role>("UPLOADER");
  const [problem, setProblem] = useState<"fill" | "rules" | null>(null);
  const { mutate, isPending, error } = useCompleteGoogle();

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const values = new FormData(event.currentTarget);
    const input = googleCompleteSchema.safeParse({
      firstName: values.get("firstName"),
      lastName: values.get("lastName"),
      role,
      acceptRules: values.has("acceptRules"),
    });
    if (input.success) {
      setProblem(null);
      mutate(input.data, { onSuccess: () => router.replace("/account") });
      return;
    }
    const fields = input.error.issues.map((issue) => issue.path[0]);
    setProblem(fields.every((field) => field === "acceptRules") ? "rules" : "fill");
  }

  return (
    <form onSubmit={onSubmit} noValidate className="flex flex-col gap-4">
      <p className="text-body text-ink">{t("googleIntro", { email: pending.email })}</p>
      <TextField name="firstName" label={t("firstName")} defaultValue={pending.firstName ?? ""} autoComplete="given-name" maxLength={100} />
      <TextField name="lastName" label={t("lastName")} defaultValue={pending.lastName ?? ""} autoComplete="family-name" maxLength={100} />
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
        {t("googleFinish")}
      </Button>
    </form>
  );
}
