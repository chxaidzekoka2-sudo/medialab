"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";

// ცვლილების შემდეგ ადმინისა და საჯარო სია თავისით ახლდება.
export function useNewsMutation<Input>(mutationFn: (input: Input) => Promise<void>, onSuccess?: () => void) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSuccess: async () => {
      await Promise.all(["admin-news", "news"].map((key) => queryClient.invalidateQueries({ queryKey: [key] })));
      onSuccess?.();
    },
  });
}
