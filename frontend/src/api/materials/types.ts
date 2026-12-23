import { z } from "zod";

export const sectionCodes = ["PRINT_MEDIA", "ON_AIR", "TV", "FRAME"] as const;
export type SectionCode = (typeof sectionCodes)[number];

export const materialSchema = z.object({
  publicId: z.string(),
  section: z.object({ code: z.enum(sectionCodes), brand: z.string() }),
  title: z.string(),
  description: z.string(),
  publishedAt: z.string(),
  coverUrl: z.string().nullable(),
  durationSeconds: z.number().nullable(),
  photoCount: z.number().nullable(),
  authors: z.array(z.object({ firstName: z.string(), lastName: z.string(), role: z.string() })),
});

export const materialDetailSchema = z.object({
  material: materialSchema.extend({ academicYear: z.number(), semester: z.enum(["FALL", "SPRING"]) }),
  audioUrl: z.string().startsWith("https://").nullable(),
  transcript: z.string().nullable(),
  videoUrl: z.string().nullable(),
  photos: z.array(z.string()),
  pdfUrl: z.string().nullable(),
});

export type MaterialDetail = z.infer<typeof materialDetailSchema>;

export const materialPageSchema = z.object({
  items: z.array(materialSchema),
  page: z.number(),
  totalPages: z.number(),
  totalItems: z.number(),
});

export type Material = z.infer<typeof materialSchema>;
export type MaterialPage = z.infer<typeof materialPageSchema>;

export const semesters = ["FALL", "SPRING"] as const;
export type Semester = (typeof semesters)[number];

export type MaterialsParams = {
  size: number;
  section?: SectionCode;
  year?: number;
  semester?: Semester;
  author?: string;
};

export const yearsSchema = z.array(z.number());
