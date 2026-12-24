"use client";

import { useMaterialsMutation } from "@/api/materials/useMaterialsMutation";
import { requestDeletion } from "./requestDeletion";

export function useRequestDeletion() {
  return useMaterialsMutation(requestDeletion);
}
