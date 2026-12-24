"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import type { RoleRequestPage } from "../types";
import { getRoleRequests } from "./getRoleRequests";

export function useRoleRequests(page: number, firstPage: RoleRequestPage) {
  return useQuery({
    queryKey: ["role-requests", page],
    queryFn: () => getRoleRequests(page),
    initialData: page === 0 ? firstPage : undefined,
    placeholderData: keepPreviousData,
  });
}
