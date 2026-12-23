"use client";

import { useNewsMutation } from "../useNewsMutation";
import { deactivateNews } from "./deactivateNews";

export function useDeactivateNews(onSuccess?: () => void) {
  return useNewsMutation(deactivateNews, onSuccess);
}
