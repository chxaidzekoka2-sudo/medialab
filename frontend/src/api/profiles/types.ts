import { z } from "zod";

export const profileSchema = z.object({ firstName: z.string(), lastName: z.string() });

export type Profile = z.infer<typeof profileSchema>;
