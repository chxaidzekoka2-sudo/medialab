"use client";

import type { MaterialInput } from "../types";
import { useMaterialsMutation } from "../useMaterialsMutation";
import { updateMyMaterial } from "./updateMyMaterial";

export function useUpdateMyMaterial(publicId: string) {
  return useMaterialsMutation((input: MaterialInput) => updateMyMaterial(publicId, input));
}
