"use client";

import { useMaterialsMutation } from "../useMaterialsMutation";
import { requestRemoval } from "./requestRemoval";

export function useRequestRemoval() {
  return useMaterialsMutation(requestRemoval);
}
