"use client";

import { useMaterialsMutation } from "@/api/materials/useMaterialsMutation";
import { rejectMaterial } from "./rejectMaterial";

export function useRejectMaterial() {
  return useMaterialsMutation(rejectMaterial);
}
