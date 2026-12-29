import { useTranslations } from "next-intl";
import type { SiteSection } from "@/api/sections/types";
import { FileUpload } from "@/components/admin/FileUpload";
import { SectionLogo } from "@/components/section/SectionLogo";
import { Button } from "@/components/ui/Button";
import { TextField } from "@/components/ui/TextField";

type Props = {
  section: SiteSection;
  onChange: (change: Partial<SiteSection>) => void;
  // undefined: ამ მიმართულებით გადატანა აღარ შეიძლება.
  onUp?: () => void;
  onDown?: () => void;
};

export function SectionFields({ section, onChange, onUp, onDown }: Props) {
  const t = useTranslations("admin.sections");
  const fixed = section.code === "STORIES";

  return (
    <fieldset className="flex flex-col gap-4 border-t border-line pt-6">
      <legend className="sr-only">{section.brand}</legend>
      <div className="grid gap-4 sm:grid-cols-2">
        <TextField label={t("brand")} value={section.brand} onChange={(e) => onChange({ brand: e.target.value })} maxLength={30} lang="en" />
        <TextField label={t("nameGe")} value={section.nameGe} onChange={(e) => onChange({ nameGe: e.target.value })} maxLength={30} lang="ka" />
      </div>
      <div className="flex flex-wrap items-start gap-4">
        <SectionLogo code={section.code} logoUrl={section.logoUrl} />
        <FileUpload kind="LOGO" onUploaded={(logoUrl) => onChange({ logoUrl })} />
        {section.logoUrl && <Button onClick={() => onChange({ logoUrl: null })}>{t("removeLogo")}</Button>}
      </div>
      {fixed ? (
        <p className="text-meta text-muted">{t("fixed")}</p>
      ) : (
        <div className="flex flex-wrap gap-2">
          <Button onClick={onUp} disabled={!onUp} aria-label={t("upLabel", { name: section.brand })}>
            {t("up")}
          </Button>
          <Button onClick={onDown} disabled={!onDown} aria-label={t("downLabel", { name: section.brand })}>
            {t("down")}
          </Button>
        </div>
      )}
    </fieldset>
  );
}
