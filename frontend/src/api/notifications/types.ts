import { z } from "zod";
import { historyActions } from "@/api/history/types";

export const notificationPageSchema = z.object({
  items: z.array(
    z.object({
      id: z.number(),
      action: z.enum(historyActions),
      materialPublicId: z.string().nullable(),
      materialTitle: z.string().nullable(),
      comment: z.string().nullable(),
      createdAt: z.string(),
      read: z.boolean(),
    }),
  ),
  page: z.number(),
  totalPages: z.number(),
});

export const inboxSchema = z.object({
  unread: z.number(),
  review: z.number(),
  materialRequests: z.number(),
  roleRequests: z.number(),
});

export type NotificationPage = z.infer<typeof notificationPageSchema>;
export type Inbox = z.infer<typeof inboxSchema>;
