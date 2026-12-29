"use client";

import { useMaterialsMutation } from "../useMaterialsMutation";
import { deleteMaterial } from "./deleteMaterial";

export function useDeleteMaterial() {
  return useMaterialsMutation(deleteMaterial);
}
