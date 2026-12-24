import { z } from "zod";

export const uploadSchema = z.object({ url: z.string().startsWith("/api/files/") });

// ზღვრები წინასწარაც მოწმდება, რომ დიდი ფაილი ტყუილად არ გაიგზავნოს.
export const fileKinds = {
  COVER: { accept: "image/jpeg,image/png,image/webp", megabytes: 5 },
  NEWS: { accept: "image/jpeg,image/png,image/webp", megabytes: 5 },
  PHOTO: { accept: "image/jpeg,image/png,image/webp", megabytes: 10 },
  PDF: { accept: "application/pdf", megabytes: 50 },
  DOCUMENT: { accept: "application/pdf", megabytes: 10 },
  LOGO: { accept: "image/svg+xml,image/png", megabytes: 1 },
} as const;

export type FileKind = keyof typeof fileKinds;
