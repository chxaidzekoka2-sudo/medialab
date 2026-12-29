import { z } from "zod";

export const notificationKinds = [
  "MATERIAL_SUBMITTED",
  "MATERIAL_APPROVED",
  "MATERIAL_RETURNED",
  "MATERIAL_REJECTED",
  "EDIT_SUBMITTED",
  "EDIT_APPROVED",
  "EDIT_RETURNED",
  "EDIT_REJECTED",
  "DEACTIVATE_REQUESTED",
  "DEACTIVATE_APPROVED",
  "DEACTIVATE_RETURNED",
  "DELETE_REQUESTED",
  "DELETE_APPROVED",
  "DELETE_RETURNED",
  "ROLE_REQUESTED",
  "ROLE_APPROVED",
  "ROLE_REJECTED",
] as const;

export const notificationPageSchema = z.object({
  items: z.array(
    z.object({
      id: z.number(),
      kind: z.enum(notificationKinds),
      materialPublicId: z.string().nullable(),
      materialTitle: z.string().nullable(),
      personName: z.string().nullable(),
      createdAt: z.string(),
      read: z.boolean(),
    }),
  ),
  page: z.number(),
  totalPages: z.number(),
});

// რისი უფლებაც მომხმარებელს არ აქვს, ნულია.
export const summarySchema = z.object({
  unread: z.number(),
  reviews: z.number(),
  roleRequests: z.number(),
  failedEmails: z.number(),
});

export type NotificationPage = z.infer<typeof notificationPageSchema>;
export type Notification = NotificationPage["items"][number];
export type Summary = z.infer<typeof summarySchema>;
