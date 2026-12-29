import type { Metadata } from "next";
import type { SectionCode } from "@/api/materials/types";
import { loadSections } from "./loadSections";

export async function sectionMetadata(code: SectionCode): Promise<Metadata> {
  return { title: (await loadSections()).find((section) => section.code === code)?.brand };
}
