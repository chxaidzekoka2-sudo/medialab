"use client";

import { useNewsMutation } from "../useNewsMutation";
import { deleteNews } from "./deleteNews";

export function useDeleteNews() {
  return useNewsMutation(deleteNews);
}
