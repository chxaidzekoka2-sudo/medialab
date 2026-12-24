"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import type { UserPage } from "../types";
import { getUsers } from "./getUsers";

export function useUsers(page: number, firstPage: UserPage) {
  return useQuery({
    queryKey: ["users", page],
    queryFn: () => getUsers(page),
    initialData: page === 0 ? firstPage : undefined,
    placeholderData: keepPreviousData,
  });
}
