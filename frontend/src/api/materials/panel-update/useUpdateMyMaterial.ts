"use client";

import type { MaterialInput } from "@/api/materials/types";
import { useMaterialsMutation } from "@/api/materials/useMaterialsMutation";
import { updateMyMaterial } from "./updateMyMaterial";

export function useUpdateMyMaterial(publicId: string) {
  return useMaterialsMutation((input: MaterialInput) => updateMyMaterial(publicId, input));
}
