"use client";

import { useMaterialsMutation } from "../useMaterialsMutation";
import { deactivateMaterial } from "./deactivateMaterial";

export function useDeactivateMaterial() {
  return useMaterialsMutation(deactivateMaterial);
}
