"use client";

import { useMutation } from "@tanstack/react-query";
import { requestRoleAgain } from "./requestRoleAgain";

export function useRequestRoleAgain() {
  return useMutation({ mutationFn: requestRoleAgain });
}
