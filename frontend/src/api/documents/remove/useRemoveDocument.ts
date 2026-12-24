"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { documentKeys, type DocumentCode } from "../types";
import { removeDocument } from "./removeDocument";

export function useRemoveDocument(code: DocumentCode) {
  const client = useQueryClient();
  return useMutation({
    mutationFn: () => removeDocument(code),
    onSettled: () => client.invalidateQueries({ queryKey: documentKeys.all }),
  });
}
