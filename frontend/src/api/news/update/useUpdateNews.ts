"use client";

import type { NewsInput } from "../types";
import { useNewsMutation } from "../useNewsMutation";
import { updateNews } from "./updateNews";

export function useUpdateNews(publicId: string, onSuccess?: () => void) {
  return useNewsMutation((input: NewsInput) => updateNews(publicId, input), onSuccess);
}
