"use client";

import { useMaterialsMutation } from "@/api/materials/useMaterialsMutation";
import { submitMaterial } from "./submitMaterial";

export function useSubmitMaterial() {
  return useMaterialsMutation(submitMaterial);
}
