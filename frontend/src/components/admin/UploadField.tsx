"use client";

import { useRef } from "react";
import type { FileKind } from "@/api/files/types";
import { TextField } from "@/components/ui/TextField";
import { FileUpload } from "./FileUpload";

type Props = { name: string; label: string; kind: FileKind; defaultValue: string };

// ბმულის ველი: ხელით ჩაწერა ან ფაილის ატვირთვა.
export function UploadField({ name, label, kind, defaultValue }: Props) {
  const field = useRef<HTMLDivElement>(null);

  return (
    <div ref={field} className="flex flex-col gap-2">
      <TextField name={name} label={label} defaultValue={defaultValue} maxLength={500} />
      <FileUpload kind={kind} onUploaded={(url) => (field.current!.querySelector("input")!.value = url)} />
    </div>
  );
}
