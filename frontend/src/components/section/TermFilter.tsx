"use client";

import { useTranslations } from "next-intl";
import { useTransition } from "react";
import { semesters, type Semester } from "@/api/materials/types";
import { SelectField } from "@/components/ui/SelectField";
import { Link, usePathname, useRouter } from "@/i18n/navigation";

type Props = { years: number[]; year?: number; semester?: Semester };

// არჩეული ფილტრი მისამართში ინახება, რომ ბმულის გაზიარება შეიძლებოდეს.
export function TermFilter({ years, year, semester }: Props) {
  const t = useTranslations("filters");
  const router = useRouter();
  const pathname = usePathname();
  const [pending, startTransition] = useTransition();

  function apply(next: { year?: string; semester?: string }) {
    const query = Object.fromEntries(
      Object.entries({ year: year ? String(year) : "", semester: semester ?? "", ...next }).filter(([, v]) => v),
    );
    startTransition(() => router.replace({ pathname, query }, { scroll: false }));
  }

  const all = { value: "", label: t("all") };

  return (
    <div role="group" aria-label={t("label")} aria-busy={pending} className="flex flex-wrap items-end gap-4 rounded-base bg-surface p-3">
      <div className="w-full sm:w-40">
        <SelectField
          label={t("year")}
          value={year ?? ""}
          onChange={(e) => apply({ year: e.target.value })}
          options={[all, ...years.map((y) => ({ value: String(y), label: `${y}–${y + 1}` }))]}
        />
      </div>
      <div className="w-full sm:w-40">
        <SelectField
          label={t("semester")}
          value={semester ?? ""}
          onChange={(e) => apply({ semester: e.target.value })}
          options={[all, ...semesters.map((s) => ({ value: s, label: t(s) }))]}
        />
      </div>
      {(year || semester) && (
        <Link href={pathname} replace scroll={false} className="py-3 text-meta text-navy underline">
          {t("clear")}
        </Link>
      )}
    </div>
  );
}
