"use client";

import { useMutation } from "@tanstack/react-query";
import { confirmEmail } from "./confirmEmail";

export function useConfirmEmail() {
  return useMutation({ mutationFn: confirmEmail });
}
