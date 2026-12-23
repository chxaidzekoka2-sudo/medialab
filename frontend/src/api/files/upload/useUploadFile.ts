"use client";

import { useMutation } from "@tanstack/react-query";
import type { FileKind } from "../types";
import { uploadFile } from "./uploadFile";

// ფაილები სათითაოდ იტვირთება, არჩევის თანმიმდევრობით; თითოეული წარმატებული მაშინვე ბრუნდება.
export function useUploadFile(kind: FileKind, onUploaded: (url: string) => void) {
  return useMutation({
    mutationFn: async (files: File[]) => {
      for (const file of files) onUploaded(await uploadFile(file, kind));
    },
  });
}
