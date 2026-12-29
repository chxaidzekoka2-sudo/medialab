import { z } from "zod";
import { roles } from "@/api/auth/types";

export const auditActions = ["REQUESTED", "APPROVED", "REJECTED", "ADDED", "REVOKED", "RESTORED"] as const;

export const auditPageSchema = z.object({
  items: z.array(
    z.object({
      id: z.number(),
      createdAt: z.string(),
      // null: მოქმედება სისტემამ შეასრულა.
      actorName: z.string().nullable(),
      action: z.enum(auditActions),
      userName: z.string(),
      userEmail: z.string(),
      role: z.enum(roles),
    }),
  ),
  page: z.number(),
  totalPages: z.number(),
});

export type AuditPage = z.infer<typeof auditPageSchema>;
