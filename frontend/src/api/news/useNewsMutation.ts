"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";

// ცვლილების შემდეგ ადმინის, საჯარო და ისტორიის სია თავისით ახლდება.
export function useNewsMutation<Input>(mutationFn: (input: Input) => Promise<void>, onSuccess?: () => void) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSuccess: async () => {
      await Promise.all(["admin-news", "news", "audit"].map((key) => queryClient.invalidateQueries({ queryKey: [key] })));
      onSuccess?.();
    },
  });
}
