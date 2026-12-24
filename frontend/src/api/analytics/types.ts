import { z } from "zod";

// თითო ამტვირთველი: დადასტურებული (ერთხელ მაინც გამოქვეყნებული), უარყოფილი და ყველა მასალა (TD-18.6).
export const analyticsPageSchema = z.object({
  items: z.array(
    z.object({
      userId: z.number(),
      firstName: z.string(),
      lastName: z.string(),
      email: z.string(),
      approved: z.number(),
      rejected: z.number(),
      total: z.number(),
    }),
  ),
  page: z.number(),
  totalPages: z.number(),
});

export type AnalyticsPage = z.infer<typeof analyticsPageSchema>;
