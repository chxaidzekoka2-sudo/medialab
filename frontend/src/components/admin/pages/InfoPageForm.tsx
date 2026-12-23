"use client";

import { useTranslations } from "next-intl";
import { useState, type FormEvent } from "react";
import { infoPageInputSchema, type AdminInfoPage, type InfoPageCode } from "@/api/pages/types";
import { useUpdateInfoPage } from "@/api/pages/update";
import { Button } from "@/components/ui/Button";
import { TextArea } from "@/components/ui/TextArea";
import { TextField } from "@/components/ui/TextField";
import { useRouter } from "@/i18n/navigation";

const languages = ["ge", "en"] as const;

export function InfoPageForm({ code, page }: { code: InfoPageCode; page: AdminInfoPage }) {
  const t = useTranslations("admin");
  const router = useRouter();
  const [invalid, setInvalid] = useState(false);
  const save = useUpdateInfoPage(code);

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const fields = new FormData(event.currentTarget);
    const text = (language: string) => ({ title: fields.get(`${language}.title`), body: fields.get(`${language}.body`) });
    const input = infoPageInputSchema.safeParse({ ge: text("ge"), en: text("en") });
    setInvalid(!input.success);
    // refresh: საჯარო გვერდი ძველ ტექსტს აღარ აჩვენებს.
    if (input.success) save.mutate(input.data, { onSuccess: () => router.refresh() });
    else save.reset();
  }

  return (
    <form onSubmit={onSubmit} onChange={() => save.isSuccess && save.reset()} noValidate className="flex max-w-3xl flex-col gap-8">
      {languages.map((language) => (
        <fieldset key={language} className="flex flex-col gap-4">
          <legend className="mb-2 font-heading text-card text-navy">{t(`pages.${language}`)}</legend>
          <TextField name={`${language}.title`} label={t("pages.title")} defaultValue={page[language].title} maxLength={200} lang={language === "ge" ? "ka" : "en"} />
          <TextArea name={`${language}.body`} label={t("pages.body")} defaultValue={page[language].body} maxLength={20000} lang={language === "ge" ? "ka" : "en"} />
        </fieldset>
      ))}
      <p className="text-meta text-muted">{t("pages.hint")}</p>
      {(invalid || save.isError) && (
        <p role="alert" className="text-meta font-bold text-ink">
          {t(invalid ? "pages.invalid" : "failed")}
        </p>
      )}
      {save.isSuccess && (
        <p role="status" className="text-meta font-bold text-navy">
          {t("pages.saved")}
        </p>
      )}
      <div>
        <Button type="submit" disabled={save.isPending}>
          {t("pages.save")}
        </Button>
      </div>
    </form>
  );
}
