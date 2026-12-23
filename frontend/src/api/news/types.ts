import { z } from "zod";
import type { Semester } from "@/api/materials/types";

export const newsSchema = z.object({
  publicId: z.string(),
  title: z.string(),
  imageUrl: z.string().nullable(),
  academicYear: z.number(),
  semester: z.enum(["FALL", "SPRING"]),
  publishedAt: z.string(),
  authors: z.array(z.object({ firstName: z.string(), lastName: z.string(), role: z.string() })),
});

export const newsPageSchema = z.object({
  items: z.array(newsSchema),
  page: z.number(),
  totalPages: z.number(),
  totalItems: z.number(),
});

export const newsDetailSchema = z.object({ news: newsSchema, body: z.string() });
export const newsYearsSchema = z.array(z.number());

export type News = z.infer<typeof newsSchema>;
export type NewsPage = z.infer<typeof newsPageSchema>;
export type NewsDetail = z.infer<typeof newsDetailSchema>;
export type NewsParams = { year?: number; semester?: Semester };
