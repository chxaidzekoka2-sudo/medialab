"use client";

import { useMaterialsMutation } from "@/api/materials/useMaterialsMutation";
import { returnMaterial } from "./returnMaterial";

export function useReturnMaterial() {
  return useMaterialsMutation(returnMaterial);
}
