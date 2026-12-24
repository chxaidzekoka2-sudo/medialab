import { z } from "zod";

// წესები და სარედაქციო პოლიტიკა (BRD 11, TD-18.8). აუტვირთავი სიაში არ ჩანს.
export const documentCodes = ["RULES", "EDITORIAL_POLICY"] as const;
export type DocumentCode = (typeof documentCodes)[number];

export const documentsSchema = z.array(
  z.object({ code: z.enum(documentCodes), url: z.string().startsWith("/api/files/"), updatedAt: z.string() }),
);

export type SiteDocument = z.infer<typeof documentsSchema>[number];

export const documentKeys = { all: ["documents"] as const };
