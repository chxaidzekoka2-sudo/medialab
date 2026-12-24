"use client";

import { useUserMutation } from "../useUserMutation";
import { addUser } from "./addUser";

export function useAddUser() {
  return useUserMutation(addUser);
}
