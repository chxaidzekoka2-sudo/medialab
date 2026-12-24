"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";

// პანელისა და საჯარო სიები, რიგები და რაოდენობები ცვლილების შემდეგ თავისით ახლდება.
export const materialKeys = ["admin-materials", "my-materials", "review", "material-requests", "inbox", "history", "materials"];

export function useMaterialsMutation<Input>(mutationFn: (input: Input) => Promise<void>) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    // შეცდომისასაც: მასალა შეიძლება სხვამ უკვე შეცვალა.
    onSettled: () => Promise.all(materialKeys.map((key) => queryClient.invalidateQueries({ queryKey: [key] }))),
  });
}
