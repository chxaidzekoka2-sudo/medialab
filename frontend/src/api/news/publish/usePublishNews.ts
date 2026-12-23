"use client";

import { useNewsMutation } from "../useNewsMutation";
import { publishNews } from "./publishNews";

export function usePublishNews(onSuccess?: () => void) {
  return useNewsMutation(publishNews, onSuccess);
}
