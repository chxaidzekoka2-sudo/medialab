import { z } from "zod";

export const healthSchema = z.object({
  backend: z.literal("ok"),
  database: z.literal("ok"),
});

export type Health = z.infer<typeof healthSchema>;
