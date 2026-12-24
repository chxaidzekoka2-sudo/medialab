import { z } from "zod";
import { roles, roleStates } from "@/api/auth/types";

export const userPageSchema = z.object({
  items: z.array(
    z.object({
      id: z.number(),
      firstName: z.string(),
      lastName: z.string(),
      email: z.string(),
      role: z.enum(roles),
      state: z.enum(roleStates),
    }),
  ),
  page: z.number(),
  totalPages: z.number(),
});

export const addUserSchema = z.object({
  firstName: z.string().trim().min(1).max(100),
  lastName: z.string().trim().min(1).max(100),
  email: z.string().trim().min(1).max(200),
  role: z.enum(roles),
});

export type UserPage = z.infer<typeof userPageSchema>;
export type User = UserPage["items"][number];
export type AddUserInput = z.infer<typeof addUserSchema>;
