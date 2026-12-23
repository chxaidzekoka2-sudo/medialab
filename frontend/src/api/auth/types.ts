import { z } from "zod";

export const meSchema = z.object({ username: z.string() });
export const loginSchema = z.object({ username: z.string().trim().min(1).max(100), password: z.string().min(1).max(72) });

export type Me = z.infer<typeof meSchema>;
export type LoginInput = z.infer<typeof loginSchema>;
