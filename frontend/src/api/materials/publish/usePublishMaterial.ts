"use client";

import { useMaterialsMutation } from "../useMaterialsMutation";
import { publishMaterial } from "./publishMaterial";

export function usePublishMaterial() {
  return useMaterialsMutation(publishMaterial);
}
