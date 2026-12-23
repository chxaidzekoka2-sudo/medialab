"use client";

import { useMutation } from "@tanstack/react-query";
import { login } from "./login";

export function useLogin() {
  return useMutation({ mutationFn: login });
}
