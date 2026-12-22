"use client";

import SearchOutlinedIcon from '@mui/icons-material/SearchOutlined';
import Form from "next/form";
import { useSearchParams } from "next/navigation";
import { useLocale, useTranslations } from "next-intl";

export function SearchForm() {
  const t = useTranslations("header");
  const locale = useLocale();
  const author = useSearchParams().get("author") ?? "";

  return (
    <Form role="search" action={`/${locale}/search`} className="flex h-12 w-full overflow-hidden rounded-base border border-field lg:w-84">
      <input
        key={author}
        type="search"
        name="author"
        defaultValue={author}
        maxLength={100}
        required
        aria-label={t("searchLabel")}
        placeholder={t("searchPlaceholder")}
        className="min-w-0 flex-1 px-3 text-meta text-ink placeholder:text-placeholder"
      />
      <button type="submit" aria-label={t("search")} className="w-12 cursor-pointer border-l border-line text-navy">
        <SearchOutlinedIcon fontSize="small" />
      </button>
    </Form>
  );
}
