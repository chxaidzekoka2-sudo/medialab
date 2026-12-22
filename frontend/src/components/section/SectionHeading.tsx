import { useTranslations } from "next-intl";
import type { SectionCode } from "@/api/materials/types";
import { SectionIcon } from "@/components/material/SectionIcon";

type Props = { code: SectionCode; brand: string; subtitle: string };

export function SectionHeading({ code, brand, subtitle }: Props) {
  const t = useTranslations("sections");
  return (
    <div className="flex items-center gap-5">
      {/* განყოფილების ლოგო ჯერ არ გვაქვს: დროებით ხატულაა. */}
      <span className="flex size-18 shrink-0 items-center justify-center rounded-base bg-indigo text-sky">
        <SectionIcon code={code} />
      </span>
      <div>
        <h1 className="font-heading text-section text-navy">{brand}</h1>
        <p className="text-lead text-muted">
          {t(`${code}.name`)} · {subtitle}
        </p>
      </div>
    </div>
  );
}
