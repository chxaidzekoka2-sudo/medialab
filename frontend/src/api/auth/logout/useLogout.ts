"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { logout } from "./logout";

export function useLogout(onSuccess: () => void) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: logout,
    onSuccess: () => {
      queryClient.clear();
      onSuccess();
    },
  });
}
