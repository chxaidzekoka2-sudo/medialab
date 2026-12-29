"use client";

import { useMaterialsMutation } from "../useMaterialsMutation";
import { createMyMaterial } from "./createMyMaterial";

export function useCreateMyMaterial() {
  return useMaterialsMutation(createMyMaterial);
}
