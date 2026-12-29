"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";

const lists = ["review", "admin-materials", "material-versions", "my-materials", "materials", "audit", "analytics", "summary"];

// სიები ახლდება შეცდომისასაც (მაგ. სხვამ უკვე გადაწყვიტა).
export function useReviewDecision<Input>(mutationFn: (input: Input) => Promise<void>) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSettled: () => Promise.all(lists.map((key) => queryClient.invalidateQueries({ queryKey: [key] }))),
  });
}
