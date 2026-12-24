"use client";

import { useMaterialsMutation } from "@/api/materials/useMaterialsMutation";
import { approveMaterial } from "./approveMaterial";

export function useApproveMaterial() {
  return useMaterialsMutation(approveMaterial);
}
