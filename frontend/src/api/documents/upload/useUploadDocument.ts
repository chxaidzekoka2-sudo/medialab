"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import type { DocumentKind } from "../types";
import { uploadDocument } from "./uploadDocument";

export function useUploadDocument(kind: DocumentKind) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (file: File) => uploadDocument(file, kind),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["documents"] }),
  });
}
