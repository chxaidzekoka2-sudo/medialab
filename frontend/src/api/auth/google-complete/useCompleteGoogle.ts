"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { completeGoogle } from "./completeGoogle";

export function useCompleteGoogle() {
  const client = useQueryClient();
  return useMutation({ mutationFn: completeGoogle, onSuccess: () => client.invalidateQueries() });
}
