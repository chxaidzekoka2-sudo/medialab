"use client";

import { useTranslations } from "next-intl";
import { useRef, useState, type FormEvent } from "react";
import { semesters } from "@/api/materials/types";
import { useCreateNews } from "@/api/news/create";
import { newsInputSchema, type AdminNews } from "@/api/news/types";
import { useUpdateNews } from "@/api/news/update";
import { UploadField } from "@/components/admin/UploadField";
import { Button } from "@/components/ui/Button";
import { SelectField } from "@/components/ui/SelectField";
import { TextArea } from "@/components/ui/TextArea";
import { TextField } from "@/components/ui/TextField";
import { useRouter } from "@/i18n/navigation";
import { AuthorFields, type AuthorRow } from "@/components/admin/AuthorFields";

const emptyRows: AuthorRow[] = [{ key: 0, firstName: "", lastName: "", role: "" }];

// item-ის გარეშე ახალი სიახლე იქმნება, item-ით იცვლება.
export function NewsForm({ item, defaultYear }: { item?: AdminNews; defaultYear: number }) {
  const t = useTranslations();
  const router = useRouter();
  const form = useRef<HTMLFormElement>(null);
  const [rows, setRows] = useState<AuthorRow[]>(item ? item.authors.map((a, key) => ({ ...a, key })) : emptyRows);
  const [invalid, setInvalid] = useState<string[]>([]);

  const create = useCreateNews();
  const update = useUpdateNews(item?.publicId ?? "");
  const save = item ? update : create;

  // შენახვის შემდეგ ფორმა სუფთავდება: Next გვერდის მდგომარეობას ინახავს.
  function done() {
    if (!item) {
      form.current?.reset();
      setRows(emptyRows);
    }
    save.reset();
    router.push("/admin/news");
    router.refresh();
  }

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const fields = Object.fromEntries(new FormData(event.currentTarget));
    const input = newsInputSchema.safeParse({ ...fields, authors: rows });
    setInvalid(input.success ? [] : [...new Set(input.error.issues.map((issue) => String(issue.path[0])))]);
    if (input.success) save.mutate(input.data, { onSuccess: done });
  }

  return (
    <form ref={form} onSubmit={onSubmit} noValidate className="flex max-w-3xl flex-col gap-5">
      <TextField name="title" label={t("table.title")} defaultValue={item?.title} maxLength={200} />
      <TextArea name="body" label={t("admin.news.body")} defaultValue={item?.body} maxLength={20000} />
      <UploadField name="imageUrl" kind="NEWS" label={t("admin.news.imageUrl")} defaultValue={item?.imageUrl ?? ""} />
      <div className="grid gap-4 sm:grid-cols-2">
        <TextField name="academicYear" type="number" label={t("admin.form.year")} defaultValue={item?.academicYear ?? defaultYear} />
        <SelectField
          name="semester"
          label={t("filters.semester")}
          defaultValue={item?.semester ?? "FALL"}
          options={semesters.map((s) => ({ value: s, label: t(`filters.${s}`) }))}
        />
      </div>
      <AuthorFields rows={rows} onChange={setRows} />
      {(invalid.length > 0 || save.isError) && (
        <p role="alert" className="text-meta font-bold text-ink">
          {invalid.length > 0
            ? t("admin.form.invalid", { fields: invalid.map((field) => t(`admin.form.fields.${field}`)).join(", ") })
            : t("admin.failed")}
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
