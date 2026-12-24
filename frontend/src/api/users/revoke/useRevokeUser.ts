"use client";

import { useUserMutation } from "../useUserMutation";
import { revokeUser } from "./revokeUser";

export function useRevokeUser() {
  return useUserMutation(revokeUser);
}
