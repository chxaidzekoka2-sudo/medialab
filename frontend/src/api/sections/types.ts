import { z } from "zod";
import { allSectionCodes } from "@/api/materials/types";

// ბრენდი, ქართული სახელი, რიგი და ლოგო: ადმინი ცვლის პანელიდან (TD-2.19).
export const sectionsSchema = z.array(
  z.object({
    code: z.enum(allSectionCodes),
    brand: z.string(),
    nameGe: z.string(),
    position: z.number(),
    logoUrl: z.string().nullable(),
  }),
);

export type SectionInfo = z.infer<typeof sectionsSchema>[number];

export const sectionInputSchema = z.object({
  brand: z.string().trim().min(1).max(100),
  nameGe: z.string().trim().min(1).max(100),
  position: z.coerce.number().int().min(1).max(99),
  logoUrl: z.string().trim().regex(/^(|\/api\/files\/[0-9a-f-]{36}\.(png|svg|jpg))$/),
});

export type SectionInput = z.infer<typeof sectionInputSchema>;
