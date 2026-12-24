"use client";

import { useTranslations } from "next-intl";
import { useState, type FormEvent } from "react";
import { sectionInputSchema, type SectionInfo } from "@/api/sections/types";
import { useUpdateSection } from "@/api/sections/update";
import { UploadField } from "@/components/admin/UploadField";
import { SectionLogo } from "@/components/section/SectionLogo";
import { Button } from "@/components/ui/Button";
import { TextField } from "@/components/ui/TextField";
import { useRouter } from "@/i18n/navigation";

// ერთი განყოფილება: ბრენდი, ქართული სახელი, რიგი, ლოგო (TD-8.17). ახალი განყოფილება არ ემატება.
export function SectionForm({ section }: { section: SectionInfo }) {
  const t = useTranslations("admin.sections");
  const router = useRouter();
  const [invalid, setInvalid] = useState(false);
  const save = useUpdateSection(section.code);

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const input = sectionInputSchema.safeParse(Object.fromEntries(new FormData(event.currentTarget)));
    setInvalid(!input.success);
    // refresh: მენიუ და განყოფილების გვერდი ახალ სახელს და ლოგოს აჩვენებს.
    if (input.success) save.mutate(input.data, { onSuccess: () => router.refresh() });
    else save.reset();
  }

  return (
    <form
      onSubmit={onSubmit}
      onChange={() => save.isSuccess && save.reset()}
      noValidate
      className="flex flex-col gap-4 rounded-base bg-surface px-6 py-6"
    >
      <div className="flex items-center gap-4">
        <SectionLogo code={section.code} logoUrl={section.logoUrl} size="small" />
        <h2 className="font-heading text-card text-navy">{section.brand}</h2>
      </div>
      <div className="grid gap-4 sm:grid-cols-[1fr_1fr_8rem]">
        <TextField name="brand" label={t("brand")} defaultValue={section.brand} maxLength={100} />
        <TextField name="nameGe" label={t("nameGe")} defaultValue={section.nameGe} maxLength={100} lang="ka" />
        <TextField name="position" type="number" label={t("position")} defaultValue={String(section.position)} min={1} max={99} />
      </div>
      <UploadField name="logoUrl" kind="LOGO" label={t("logo")} defaultValue={section.logoUrl ?? ""} />
      {(invalid || save.isError) && (
        <p role="alert" className="text-meta font-bold text-ink">
          {t(invalid ? "invalid" : "failed")}
        </p>
      )}
      {save.isSuccess && (
        <p role="status" className="text-meta font-bold text-navy">
          {t("saved")}
        </p>
      )}
      <div>
        <Button type="submit" disabled={save.isPending}>
          {t("save")}
        </Button>
      </div>
    </form>
  );
}
