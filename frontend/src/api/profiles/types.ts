import { z } from "zod";

// საჯარო პროფილი: ელფოსტა არ ბრუნდება (TD-18.5).
export const profileSchema = z.object({ code: z.string(), firstName: z.string(), lastName: z.string() });

export type Profile = z.infer<typeof profileSchema>;
