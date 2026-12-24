"use client";

import { useTranslations } from "next-intl";
import { useRef, useState, type FormEvent } from "react";
import { useCreateMaterial } from "@/api/materials/create";
import { useCreateMyMaterial } from "@/api/materials/panel-create";
import { useUpdateMyMaterial } from "@/api/materials/panel-update";
import { allSectionCodes, materialInputSchema, semesters, type AdminMaterial, type SectionCode } from "@/api/materials/types";
import { useUpdateMaterial } from "@/api/materials/update";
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

type Props = { item?: AdminMaterial; defaultYear: number; mode?: "admin" | "panel" };

// item-ის გარეშე ახალი მასალა იქმნება, item-ით იცვლება. განყოფილება შექმნის შემდეგ არ იცვლება.
// admin: ადმინის ცვლილება მაშინვე მოქმედებს; panel: საკუთარი მასალა (გამოქვეყნებულის შესწორება მოთხოვნაა).
export function MaterialForm({ item, defaultYear, mode = "admin" }: Props) {
  const t = useTranslations();
  const router = useRouter();
  const form = useRef<HTMLFormElement>(null);
  const [section, setSection] = useState<SectionCode>(item?.section ?? "PRINT_MEDIA");
  const [rows, setRows] = useState<AuthorRow[]>(item?.authors.length ? item.authors.map((a, key) => ({ ...a, email: a.email ?? "", key })) : emptyRows);
  const [invalid, setInvalid] = useState<string[]>([]);
  const adminCreate = useCreateMaterial();
  const adminUpdate = useUpdateMaterial(item?.publicId ?? "");
  const panelCreate = useCreateMyMaterial();
  const panelUpdate = useUpdateMyMaterial(item?.publicId ?? "");
  const save = mode === "panel" ? (item ? panelUpdate : panelCreate) : item ? adminUpdate : adminCreate;
  const listPath = mode === "panel" ? "/admin/my" : "/admin/materials";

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
    const authors = rows.filter((row) => row.firstName || row.lastName || row.role);
    const input = materialInputSchema.safeParse({ ...workDefaults, ...fields, section, authors });
    setInvalid(input.success ? [] : [...new Set(input.error.issues.map((issue) => String(issue.path[0])))]);
    if (input.success) save.mutate(input.data, { onSuccess: done });
  }

  const error = save.error && t(save.error.message === apiErrors.incomplete ? "admin.actions.incomplete" : "admin.failed");

  return (
    <form ref={form} onSubmit={onSubmit} noValidate className="flex max-w-3xl flex-col gap-5">
      <SelectField
        label={t("admin.materials.section")}
        value={section}
        onChange={(e) => setSection(allSectionCodes.find((code) => code === e.target.value) ?? section)}
        disabled={Boolean(item)}
        options={allSectionCodes.map((code) => ({ value: code, label: t(`sections.${code}.name`) }))}
      />
      <p className="text-meta text-muted">{t("admin.materials.hint")}</p>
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
      <AuthorFields rows={rows} onChange={setRows} withSupervisor withEmail />
      {(invalid.length > 0 || error) && (
        <p role="alert" className="text-meta font-bold text-ink">
          {invalid.length > 0
            ? t("admin.form.invalid", { fields: invalid.map((field) => t(`admin.form.fields.${field}`)).join(", ") })
            : error}
        </p>
      )}
      <div>
        <Button type="submit" disabled={save.isPending}>
          {t("admin.form.save")}
        </Button>
      </div>
    </form>
  );
}
