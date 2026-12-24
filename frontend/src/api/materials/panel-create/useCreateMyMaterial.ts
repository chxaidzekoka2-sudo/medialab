"use client";

import { useMaterialsMutation } from "@/api/materials/useMaterialsMutation";
import { createMyMaterial } from "./createMyMaterial";

export function useCreateMyMaterial() {
  return useMaterialsMutation(createMyMaterial);
}
