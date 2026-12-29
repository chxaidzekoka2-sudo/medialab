"use client";

import { useReviewDecision } from "../useReviewDecision";
import { approveMaterial } from "./approveMaterial";

export function useApproveMaterial() {
  return useReviewDecision(approveMaterial);
}
