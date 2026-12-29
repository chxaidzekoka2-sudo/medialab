"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";

// ცვლილების შემდეგ ყველა სია თავისით ახლდება.
export function useMaterialsMutation<Input>(mutationFn: (input: Input) => Promise<void>) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSuccess: () =>
      Promise.all(["admin-materials", "material-versions", "my-materials", "materials", "review", "audit", "analytics", "summary"].map((key) => queryClient.invalidateQueries({ queryKey: [key] }))),
  });
}
