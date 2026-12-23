"use client";

import { useMutation } from "@tanstack/react-query";
import { login } from "./login";

export function useLogin(onSuccess: () => void) {
  return useMutation({ mutationFn: login, onSuccess });
}
