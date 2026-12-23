"use client";

import { useMaterialsMutation } from "../useMaterialsMutation";
import { createMaterial } from "./createMaterial";

export function useCreateMaterial() {
  return useMaterialsMutation(createMaterial);
}
