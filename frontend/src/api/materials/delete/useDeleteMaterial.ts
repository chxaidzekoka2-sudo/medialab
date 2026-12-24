"use client";

import { useMaterialsMutation } from "@/api/materials/useMaterialsMutation";
import { deleteMaterial } from "./deleteMaterial";

export function useDeleteMaterial() {
  return useMaterialsMutation(deleteMaterial);
}
