"use client";

import { useMaterialsMutation } from "@/api/materials/useMaterialsMutation";
import { requestDeactivation } from "./requestDeactivation";

export function useRequestDeactivation() {
  return useMaterialsMutation(requestDeactivation);
}
