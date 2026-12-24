"use client";

import { useMaterialsMutation } from "@/api/materials/useMaterialsMutation";
import { approveMaterialRequest } from "./approveMaterialRequest";

export function useApproveMaterialRequest() {
  return useMaterialsMutation(approveMaterialRequest);
}
