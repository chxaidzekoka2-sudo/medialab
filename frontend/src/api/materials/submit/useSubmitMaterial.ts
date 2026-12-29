"use client";

import { useMaterialsMutation } from "../useMaterialsMutation";
import { submitMaterial } from "./submitMaterial";

export function useSubmitMaterial() {
  return useMaterialsMutation(submitMaterial);
}
