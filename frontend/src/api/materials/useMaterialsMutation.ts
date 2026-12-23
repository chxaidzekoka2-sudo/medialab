"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";

// ცვლილების შემდეგ ადმინისა და საჯარო სია თავისით ახლდება.
export function useMaterialsMutation<Input>(mutationFn: (input: Input) => Promise<void>) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSuccess: () =>
      Promise.all(["admin-materials", "materials"].map((key) => queryClient.invalidateQueries({ queryKey: [key] }))),
  });
}
