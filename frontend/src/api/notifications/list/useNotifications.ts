"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import type { NotificationPage } from "../types";
import { getNotifications } from "./getNotifications";

export function useNotifications(page: number, firstPage: NotificationPage) {
  return useQuery({
    queryKey: ["notifications", page],
    queryFn: () => getNotifications(page),
    initialData: page === 0 ? firstPage : undefined,
    placeholderData: keepPreviousData,
    staleTime: 0,
  });
}
