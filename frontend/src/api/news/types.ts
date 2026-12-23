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

export const newsStatuses = ["DRAFT", "PUBLISHED", "DEACTIVATED"] as const;
export type NewsStatus = (typeof newsStatuses)[number];

export const adminNewsPageSchema = z.object({
  items: z.array(
    z.object({ publicId: z.string(), title: z.string(), status: z.enum(newsStatuses), publishedAt: z.string().nullable() }),
  ),
  page: z.number(),
  totalPages: z.number(),
});

const required = (max: number) => z.string().trim().min(1).max(max);

// ფორმის შემოწმება; იგივე წესები ბექშიც მოწმდება.
export const newsInputSchema = z.object({
  title: required(200),
  body: required(20000),
  imageUrl: z.string().trim().max(500).regex(/^(|https:\/\/\S+|\/(?!\/)\S*)$/),
  academicYear: z.coerce.number().int().min(2000).max(2100),
  semester: z.enum(["FALL", "SPRING"]),
  authors: z.array(z.object({ firstName: required(100), lastName: required(100), role: required(100) })).min(1).max(10),
});

export const adminNewsSchema = z.object({
  publicId: z.string(),
  title: z.string(),
  body: z.string(),
  imageUrl: z.string().nullable(),
  academicYear: z.number(),
  semester: z.enum(["FALL", "SPRING"]),
  status: z.enum(newsStatuses),
  authors: z.array(z.object({ firstName: z.string(), lastName: z.string(), role: z.string() })),
});

export type AdminNewsPage = z.infer<typeof adminNewsPageSchema>;
export type AdminNews = z.infer<typeof adminNewsSchema>;
export type NewsInput = z.infer<typeof newsInputSchema>;
