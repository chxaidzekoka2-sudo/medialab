"use client";

import { useTranslations } from "next-intl";
import { useEffect, useState, type FormEvent } from "react";
import { sectionsInputSchema, type SiteSection } from "@/api/sections/types";
import { useUpdateSections } from "@/api/sections/update";
import { Button } from "@/components/ui/Button";
import { useRouter } from "@/i18n/navigation";
import { SectionFields } from "./SectionFields";

export function SectionsForm({ initial }: { initial: SiteSection[] }) {
  const t = useTranslations("admin");
  const router = useRouter();
  const [sections, setSections] = useState(initial);
  const [invalid, setInvalid] = useState(false);
  const { mutate, isPending, isError, isSuccess, reset } = useUpdateSections();

  // გვერდის დატოვებისას ძველი შეტყობინება იშლება: Next გვერდის მდგომარეობას ინახავს.
  useEffect(() => reset, [reset]);

  function change(next: (current: SiteSection[]) => SiteSection[]) {
    setSections(next);
    if (isSuccess) reset();
  }

  function swap(first: number) {
    change((current) => current.map((item, i) => (i === first ? current[first + 1] : i === first + 1 ? current[first] : item)));
  }

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const input = sectionsInputSchema.safeParse({ sections: sections.map((item) => ({ ...item, logoUrl: item.logoUrl ?? "" })) });
    setInvalid(!input.success);
    // refresh: მენიუ და საჯარო გვერდები ძველ სახელს აღარ აჩვენებს.
    if (input.success) mutate(input.data, { onSuccess: () => router.refresh() });
    else reset();
  }

  // ბოლო, SEU Stories, ადგილს არ იცვლის.
  const lastMovable = sections.length - 2;

  return (
    <form onSubmit={onSubmit} noValidate className="flex max-w-3xl flex-col gap-8">
      {sections.map((section, index) => (
        <SectionFields
          key={section.code}
          section={section}
          onChange={(patch) => change((current) => current.map((item) => (item.code === section.code ? { ...item, ...patch } : item)))}
          onUp={index > 0 && index <= lastMovable ? () => swap(index - 1) : undefined}
          onDown={index < lastMovable ? () => swap(index) : undefined}
        />
      ))}
      {(invalid || isError) && (
        <p role="alert" className="text-meta font-bold text-ink">
          {t(invalid ? "sections.invalid" : "failed")}
        </p>
      )}
      {isSuccess && (
        <p role="status" className="text-meta font-bold text-navy">
          {t("pages.saved")}
        </p>
      )}
      <div>
        <Button type="submit" disabled={isPending}>
          {t("pages.save")}
        </Button>
      </div>
    </form>
  );
}
