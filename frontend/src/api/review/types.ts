import { z } from "zod";
import { formAuthorSchema, materialDetailSchema } from "@/api/materials/types";

// რა ელოდება გადაწყვეტილებას; მოხსნასა და წაშლას მხოლოდ ადმინი იღებს.
export const reviewKinds = ["MATERIAL", "EDIT", "DEACTIVATE", "DELETE"] as const;
export type ReviewKind = (typeof reviewKinds)[number];

export const reviewPageSchema = z.object({
  items: z.array(
    z.object({
      publicId: z.string(),
      title: z.string(),
      sectionBrand: z.string(),
      creatorName: z.string().nullable(),
      submittedAt: z.string(),
      kind: z.enum(reviewKinds),
    }),
  ),
  page: z.number(),
  totalPages: z.number(),
});

export const reviewSchema = z.object({
  detail: materialDetailSchema,
  creatorName: z.string().nullable(),
  submittedAt: z.string(),
  kind: z.enum(reviewKinds),
  // შესწორების ველები, რომლებიც საიტის ვერსიისგან განსხვავდება.
  changed: z.array(
    z.enum([
      "title",
      "description",
      "coverUrl",
      "academicYear",
      "semester",
      "authors",
      "pdfUrl",
      "audioUrl",
      "transcript",
      "body",
      "videoUrl",
      "durationSeconds",
      "photos",
    ]),
  ),
  // ავტორები, რომელთა პროფილშიც ნამუშევარი გამოჩნდება.
  linkedAuthors: z.array(formAuthorSchema),
});

export const commentSchema = z.string().trim().min(1).max(2000);

export type ReviewPage = z.infer<typeof reviewPageSchema>;
export type Review = z.infer<typeof reviewSchema>;
// kind: რას ხედავდა გადამწყვეტი; თუ მოთხოვნა ამასობაში შეიცვალა, ბექი უარს ამბობს.
export type DecisionInput = { publicId: string; kind: ReviewKind };
export type RefusalInput = DecisionInput & { comment: string };
