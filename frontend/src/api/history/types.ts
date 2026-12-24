import { z } from "zod";

export const historyActions = [
  "CREATED", "UPDATED", "SUBMITTED", "APPROVED", "RETURNED", "REJECTED", "PUBLISHED", "DEACTIVATED", "DELETED",
  "EDIT_REQUESTED", "EDIT_APPROVED", "EDIT_RETURNED", "DEACTIVATION_REQUESTED", "DELETION_REQUESTED", "REQUEST_DECLINED",
  "ROLE_REQUESTED", "ROLE_APPROVED", "ROLE_REJECTED", "USER_ADDED", "ROLE_REVOKED", "ROLE_RESTORED",
] as const;

export const historyPageSchema = z.object({
  items: z.array(
    z.object({
      id: z.number(),
      at: z.string(),
      actorName: z.string(),
      action: z.enum(historyActions),
      materialPublicId: z.string().nullable(),
      materialTitle: z.string().nullable(),
      targetName: z.string().nullable(),
      comment: z.string().nullable(),
    }),
  ),
  page: z.number(),
  totalPages: z.number(),
});

export type HistoryPage = z.infer<typeof historyPageSchema>;
