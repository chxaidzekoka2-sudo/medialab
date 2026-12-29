import { z } from "zod";
import { sectionCodes } from "@/api/materials/types";

export const siteSectionSchema = z.object({
  code: z.enum(sectionCodes),
  brand: z.string(),
  nameGe: z.string(),
  // null: ლოგო არ არის ატვირთული, საიტზე ხატულა ჩანს.
  logoUrl: z.string().startsWith("/api/files/").nullable(),
});

const name = z.string().trim().min(1).max(30);

// ყველა ერთად ინახება; საიტზე ამავე რიგით ჩანს.
export const sectionsInputSchema = z.object({
  sections: z.array(z.object({ code: z.enum(sectionCodes), brand: name, nameGe: name, logoUrl: z.string() })),
});

export type SiteSection = z.infer<typeof siteSectionSchema>;
export type SectionsInput = z.infer<typeof sectionsInputSchema>;

// საწყისი მნიშვნელობები: ჩანს, სანამ ან თუ სია ვერ ჩაიტვირთა. ცარიელ სახელს თარგმანის ფაილი ავსებს.
const brands = { PRINT_MEDIA: "SEU Print Media", ON_AIR: "SEU On Air", TV: "SEU TV", FRAME: "SEU Frame", STORIES: "SEU Stories" };
export const defaultSections: SiteSection[] = sectionCodes.map((code) => ({ code, brand: brands[code], nameGe: "", logoUrl: null }));
