"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import type { VersionPage } from "../types";
import { getVersions } from "./getVersions";

export function useVersions(publicId: string, page: number, firstPage: VersionPage) {
  return useQuery({
    queryKey: ["material-versions", publicId, page],
    queryFn: () => getVersions(publicId, page),
    initialData: page === 0 ? firstPage : undefined,
    placeholderData: keepPreviousData,
  });
}
