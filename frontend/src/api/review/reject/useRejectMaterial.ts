"use client";

import { useReviewDecision } from "../useReviewDecision";
import { rejectMaterial } from "./rejectMaterial";

export function useRejectMaterial() {
  return useReviewDecision(rejectMaterial);
}
