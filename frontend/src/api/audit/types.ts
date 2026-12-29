import { z } from "zod";
import { roles } from "@/api/auth/types";

export const auditActions = [
  "REQUESTED",
  "APPROVED",
  "REJECTED",
  "ADDED",
  "REVOKED",
  "RESTORED",
  "MATERIAL_ADDED",
  "MATERIAL_EDITED",
  "MATERIAL_SUBMITTED",
  "MATERIAL_APPROVED",
  "MATERIAL_RETURNED",
  "MATERIAL_REJECTED",
  "MATERIAL_PUBLISHED",
  "MATERIAL_DEACTIVATED",
  "MATERIAL_DELETED",
  "EDIT_SAVED",
  "EDIT_SUBMITTED",
  "EDIT_APPROVED",
  "EDIT_RETURNED",
  "EDIT_REJECTED",
  "DEACTIVATE_REQUESTED",
  "DEACTIVATE_RETURNED",
  "DELETE_REQUESTED",
  "DELETE_RETURNED",
  "NEWS_DELETED",
] as const;

export const auditPageSchema = z.object({
  items: z.array(
    z.object({
      id: z.number(),
      createdAt: z.string(),
      // null: მოქმედება სისტემამ შეასრულა.
      actorName: z.string().nullable(),
      action: z.enum(auditActions),
      // ივსება ან მომხმარებლის ველები, ან მასალისა და სიახლის.
      userName: z.string().nullable(),
      userEmail: z.string().nullable(),
      role: z.enum(roles).nullable(),
      materialTitle: z.string().nullable(),
    }),
  ),
  page: z.number(),
  totalPages: z.number(),
});

export type AuditPage = z.infer<typeof auditPageSchema>;
