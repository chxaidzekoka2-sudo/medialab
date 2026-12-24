"use client";

import { useRoleRequestDecision } from "../useRoleRequestDecision";
import { rejectRoleRequest } from "./rejectRoleRequest";

export function useRejectRoleRequest() {
  return useRoleRequestDecision(rejectRoleRequest);
}
