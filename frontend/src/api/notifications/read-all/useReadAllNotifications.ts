"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { readAllNotifications } from "./readAllNotifications";

export function useReadAllNotifications() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: readAllNotifications,
    onSuccess: () => Promise.all(["notifications", "inbox"].map((key) => queryClient.invalidateQueries({ queryKey: [key] }))),
  });
}
