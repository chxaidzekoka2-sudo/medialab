import { z } from "zod";

export const documentKinds = ["RULES", "EDITORIAL_POLICY"] as const;

export const documentMegabytes = 10;

export const documentSchema = z.object({
  kind: z.enum(documentKinds),
  url: z.string().startsWith("/api/files/"),
  uploadedAt: z.string(),
});

export type DocumentKind = (typeof documentKinds)[number];
export type SiteDocument = z.infer<typeof documentSchema>;
