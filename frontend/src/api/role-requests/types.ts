import { z } from "zod";
import { roles } from "@/api/auth/types";

export const roleRequestPageSchema = z.object({
  items: z.array(
    z.object({
      id: z.number(),
      firstName: z.string(),
      lastName: z.string(),
      email: z.string(),
      role: z.enum(roles),
    }),
  ),
  page: z.number(),
  totalPages: z.number(),
});

export type RoleRequestPage = z.infer<typeof roleRequestPageSchema>;
export type RoleRequest = RoleRequestPage["items"][number];
