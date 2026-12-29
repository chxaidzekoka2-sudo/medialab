"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";

// სია ახლდება შეცდომისასაც (მაგ. სხვა ადმინმა უკვე შეცვალა).
export function useUserMutation<Input>(mutationFn: (input: Input) => Promise<void>) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSettled: () => Promise.all(["users", "audit", "analytics"].map((key) => queryClient.invalidateQueries({ queryKey: [key] }))),
  });
}
