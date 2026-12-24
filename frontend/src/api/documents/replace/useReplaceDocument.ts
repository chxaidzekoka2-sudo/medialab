"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { documentKeys, type DocumentCode } from "../types";
import { replaceDocument } from "./replaceDocument";

export function useReplaceDocument(code: DocumentCode) {
  const client = useQueryClient();
  return useMutation({
    mutationFn: (url: string) => replaceDocument(code, url),
    onSettled: () => client.invalidateQueries({ queryKey: documentKeys.all }),
  });
}
