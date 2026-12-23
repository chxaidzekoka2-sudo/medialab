"use client";

import { useNewsMutation } from "../useNewsMutation";
import { createNews } from "./createNews";

export function useCreateNews(onSuccess?: () => void) {
  return useNewsMutation(createNews, onSuccess);
}
