"use client";

import type { MaterialInput } from "../types";
import { useMaterialsMutation } from "../useMaterialsMutation";
import { updateMaterial } from "./updateMaterial";

export function useUpdateMaterial(publicId: string) {
  return useMaterialsMutation((input: MaterialInput) => updateMaterial(publicId, input));
}
