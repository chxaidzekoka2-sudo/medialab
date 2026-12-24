"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";

// სია ახლდება წარმატებისას და შეცდომისასაც (მაგ. სხვა ადმინმა უკვე გადაწყვიტა).
export function useRoleRequestDecision(mutationFn: (id: number) => Promise<void>) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSettled: () => queryClient.invalidateQueries({ queryKey: ["role-requests"] }),
  });
}
