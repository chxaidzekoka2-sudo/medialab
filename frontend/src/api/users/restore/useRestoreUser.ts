"use client";

import { useUserMutation } from "../useUserMutation";
import { restoreUser } from "./restoreUser";

export function useRestoreUser() {
  return useUserMutation(restoreUser);
}
