import { z } from "zod";
import { materialDetailSchema } from "@/api/materials/types";

export const reviewPageSchema = z.object({
  items: z.array(
    z.object({
      publicId: z.string(),
      title: z.string(),
      sectionBrand: z.string(),
      creatorName: z.string().nullable(),
      submittedAt: z.string(),
    }),
  ),
  page: z.number(),
  totalPages: z.number(),
});

export const reviewSchema = z.object({
  detail: materialDetailSchema,
  creatorName: z.string().nullable(),
  submittedAt: z.string(),
});

export const commentSchema = z.string().trim().min(1).max(2000);

export type ReviewPage = z.infer<typeof reviewPageSchema>;
export type Review = z.infer<typeof reviewSchema>;
export type RefusalInput = { publicId: string; comment: string };
