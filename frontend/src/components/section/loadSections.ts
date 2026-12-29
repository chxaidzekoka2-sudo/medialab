import { connection } from "next/server";
import { cache } from "react";
import { getSections } from "@/api/sections/list";
import { defaultSections, type SiteSection } from "@/api/sections/types";

// ერთ მოთხოვნაზე ერთხელ იკითხება: მენიუს, სათაურსა და გვერდს საერთო აქვთ.
export const loadSections = cache(async (): Promise<SiteSection[]> => {
  await connection();
  return getSections().catch(() => defaultSections);
});
