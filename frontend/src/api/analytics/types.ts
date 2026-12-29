import { z } from "zod";

export const analyticsPageSchema = z.object({
  items: z.array(
    z.object({
      id: z.number(),
      firstName: z.string(),
      lastName: z.string(),
      email: z.string(),
      approved: z.number(),
      rejected: z.number(),
    }),
  ),
  page: z.number(),
  totalPages: z.number(),
});

export type AnalyticsPage = z.infer<typeof analyticsPageSchema>;
