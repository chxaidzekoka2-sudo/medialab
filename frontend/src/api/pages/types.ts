import { z } from "zod";

export const infoPageSchema = z.object({ title: z.string(), body: z.string() });

export type InfoPage = z.infer<typeof infoPageSchema>;
export type InfoPageCode = "about" | "contact";

export const infoPageCodes = ["about", "contact"] as const;

const textInput = z.object({ title: z.string().trim().min(1).max(200), body: z.string().trim().min(1).max(20000) });
export const infoPageInputSchema = z.object({ ge: textInput, en: textInput });
export const adminInfoPageSchema = z.object({ ge: infoPageSchema, en: infoPageSchema });

export type InfoPageInput = z.infer<typeof infoPageInputSchema>;
export type AdminInfoPage = z.infer<typeof adminInfoPageSchema>;
