import { z } from "zod";

export const infoPageSchema = z.object({ title: z.string(), body: z.string() });

export type InfoPage = z.infer<typeof infoPageSchema>;
export type InfoPageCode = "about" | "contact";
