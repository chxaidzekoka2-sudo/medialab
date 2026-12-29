"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";

export function useReadMutation<Input>(mutationFn: (input: Input) => Promise<void>) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSettled: () =>
      Promise.all(["notifications", "summary"].map((key) => queryClient.invalidateQueries({ queryKey: [key] }))),
  });
}
