import type { SectionCode } from "@/api/materials/types";
import type { SectionInfo } from "@/api/sections/types";

export const sectionHrefs: Record<SectionCode, string> = {
  PRINT_MEDIA: "/print-media",
  ON_AIR: "/on-air",
  TV: "/tv",
  FRAME: "/frame",
  STORIES: "/stories",
};

// ბაზა მიუწვდომელია: ძველი სახელები და რიგი.
const fallback: Record<SectionCode, string> = {
  PRINT_MEDIA: "SEU Print Media",
  ON_AIR: "SEU On Air",
  TV: "SEU TV",
  FRAME: "SEU Frame",
  STORIES: "SEU Stories",
};

export type SectionView = { code: SectionCode; href: string; brand: string; name: string; logoUrl: string | null };

// ქართული სახელი ბაზიდანაა (ადმინი ცვლის); ინგლისურ ვერსიაში თარგმანი ჩანს.
export function sectionViews(
  codes: readonly SectionCode[],
  sections: SectionInfo[] | null,
  locale: string,
  translatedName: (code: SectionCode) => string,
): SectionView[] {
  const known = sections?.filter((s) => codes.includes(s.code)) ?? [];
  const ordered = known.length ? [...known].sort((a, b) => a.position - b.position).map((s) => s.code) : [...codes];
  return ordered.map((code) => {
    const info = known.find((s) => s.code === code);
    return {
      code,
      href: sectionHrefs[code],
      brand: info?.brand ?? fallback[code],
      name: locale === "ge" && info ? info.nameGe : translatedName(code),
      logoUrl: info?.logoUrl ?? null,
    };
  });
}
