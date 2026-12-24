"use client";

import { useRoleRequestDecision } from "../useRoleRequestDecision";
import { approveRoleRequest } from "./approveRoleRequest";

export function useApproveRoleRequest() {
  return useRoleRequestDecision(approveRoleRequest);
}
