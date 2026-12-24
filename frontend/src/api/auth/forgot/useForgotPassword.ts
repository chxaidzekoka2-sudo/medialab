"use client";

import { useMutation } from "@tanstack/react-query";
import { forgotPassword } from "./forgotPassword";

export function useForgotPassword() {
  return useMutation({ mutationFn: forgotPassword });
}
