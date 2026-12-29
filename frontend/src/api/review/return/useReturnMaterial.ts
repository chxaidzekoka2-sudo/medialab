"use client";

import { useReviewDecision } from "../useReviewDecision";
import { returnMaterial } from "./returnMaterial";

export function useReturnMaterial() {
  return useReviewDecision(returnMaterial);
}
