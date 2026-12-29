"use client";

import { useTranslations } from "next-intl";
import { useRef, useState, type FormEvent } from "react";
import { materialInputSchema, sectionCodes, semesters, type AdminMaterial, type MaterialInput, type SectionCode } from "@/api/materials/types";
import { useSections } from "@/api/sections/list";
import { useSectionName } from "@/components/section/useSectionName";
import { AuthorFields, type AuthorRow } from "@/components/admin/AuthorFields";
import { UploadField } from "@/components/admin/UploadField";
import { Button } from "@/components/ui/Button";
import { SelectField } from "@/components/ui/SelectField";
import { TextArea } from "@/components/ui/TextArea";
import { TextField } from "@/components/ui/TextField";
import { useRouter } from "@/i18n/navigation";
import { apiErrors } from "@/lib/api-client";
import { WorkFields } from "./WorkFields";

const emptyRows: AuthorRow[] = [{ key: 0, firstName: "", lastName: "", role: "" }];
const workDefaults = { pdfUrl: "", audioUrl: "", transcript: "", videoUrl: "", durationSeconds: "", photos: "", body: "" };

type Props = {
  item?: AdminMaterial;
  defaultYear: number;
  save: {
    mutate: (input: MaterialInput, options: { onSuccess: () => void }) => void;
    isPending: boolean;
    error: Error | null;
    reset: () => void;
  };
  listPath: string;
  readOnly?: boolean;
};

// item-ის გარეშე ახალი მასალა იქმნება, item-ით იცვლება. განყოფილება შექმნის შემდეგ არ იცვლება.
export function MaterialForm({ item, defaultYear, save, listPath, readOnly }: Props) {
  const t = useTranslations();
  const sections = useSections();
  const sectionName = useSectionName();
  const router = useRouter();
  const form = useRef<HTMLFormElement>(null);
  const [section, setSection] = useState<SectionCode>(item?.section ?? "PRINT_MEDIA");
  const [rows, setRows] = useState<AuthorRow[]>(item?.authors.length ? item.authors.map((a, key) => ({ ...a, key })) : emptyRows);
  const [invalid, setInvalid] = useState<string[]>([]);

  // შენახვის შემდეგ ფორმა სუფთავდება: Next გვერდის მდგომარეობას ინახავს.
  function done() {
    if (!item) {
      form.current?.reset();
      setRows(emptyRows);
      setSection("PRINT_MEDIA");
    }
    save.reset();
    router.push(listPath);
    router.refresh();
  }

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const fields = Object.fromEntries(new FormData(event.currentTarget));
    // სრულიად ცარიელი ავტორის ხაზი მონახაზში არ ითვლება.
    const authors = rows.filter((row) => row.firstName || row.lastName || row.role || row.email || row.kind).map((row) => ({ ...row, email: row.email ?? "", program: row.program ?? "" }));
    const input = materialInputSchema.safeParse({ ...workDefaults, ...fields, section, authors });
    setInvalid(input.success ? [] : [...new Set(input.error.issues.map((issue) => String(issue.path[0])))]);
    if (input.success) save.mutate(input.data, { onSuccess: done });
  }

  function errorText() {
    if (!save.error) return null;
    if (save.error.message === apiErrors.conflict) return t("admin.conflict");
    if (save.error.message === apiErrors.emailDomain) return t("admin.form.authorEmailInvalid");
    return t(save.error.message === apiErrors.incomplete ? "admin.actions.incomplete" : "admin.failed");
  }
  const error = errorText();

  return (
    <form ref={form} onSubmit={onSubmit} noValidate>
      <fieldset disabled={readOnly} className="flex max-w-3xl flex-col gap-5">
        <SelectField
          label={t("admin.materials.section")}
          value={section}
          onChange={(e) => setSection(sectionCodes.find((code) => code === e.target.value) ?? section)}
          disabled={Boolean(item)}
          options={sections.map((item) => ({ value: item.code, label: sectionName(item) }))}
        />
        <p className="text-meta text-muted">{t(readOnly ? "panel.locked" : "admin.materials.hint")}</p>
        <TextField name="title" label={t("table.title")} defaultValue={item?.title} maxLength={200} />
        <TextArea name="description" label={t("admin.materials.description")} defaultValue={item?.description} maxLength={20000} />
        <UploadField name="coverUrl" kind="COVER" label={t("admin.materials.coverUrl")} defaultValue={item?.coverUrl ?? ""} />
        <div className="grid gap-4 sm:grid-cols-2">
          <TextField name="academicYear" type="number" label={t("admin.form.year")} defaultValue={item?.academicYear ?? defaultYear} />
          <SelectField
            name="semester"
            label={t("filters.semester")}
            defaultValue={item?.semester ?? "FALL"}
            options={semesters.map((s) => ({ value: s, label: t(`filters.${s}`) }))}
          />
        </div>
        <WorkFields key={section} section={section} item={item} />
        <AuthorFields rows={rows} onChange={setRows} forMaterial />
        {(invalid.length > 0 || error) && (
          <p role="alert" className="text-meta font-bold text-ink">
            {invalid.length > 0
              ? t("admin.form.invalid", { fields: invalid.map((field) => t(`admin.form.fields.${field}`)).join(", ") })
              : error}
          </p>
        )}
        {!readOnly && (
          <div>
            <Button type="submit" disabled={save.isPending}>
              {t("admin.form.save")}
            </Button>
          </div>
        )}
      </fieldset>
    </form>
  );
}
