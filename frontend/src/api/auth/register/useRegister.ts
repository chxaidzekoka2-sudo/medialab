"use client";

import { useMutation } from "@tanstack/react-query";
import { register } from "./register";

export function useRegister() {
  return useMutation({ mutationFn: register });
}
