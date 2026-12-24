"use client";

import { useMaterialsMutation } from "@/api/materials/useMaterialsMutation";
import { declineMaterialRequest } from "./declineMaterialRequest";

export function useDeclineMaterialRequest() {
  return useMaterialsMutation(declineMaterialRequest);
}
