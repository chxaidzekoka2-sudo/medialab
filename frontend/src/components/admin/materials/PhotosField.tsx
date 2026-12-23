"use client";

import { useRef } from "react";
import { FileUpload } from "@/components/admin/FileUpload";
import { TextArea } from "@/components/ui/TextArea";

// ატვირთული ფოტოს ბმული სიის ბოლოს ემატება; თანმიმდევრობა ხაზებით იცვლება.
export function PhotosField({ label, defaultValue }: { label: string; defaultValue: string }) {
  const field = useRef<HTMLDivElement>(null);

  function append(url: string) {
    const area = field.current!.querySelector("textarea")!;
    area.value = [area.value.trim(), url].filter(Boolean).join("\n");
  }

  return (
    <div ref={field} className="flex flex-col gap-2">
      <TextArea name="photos" label={label} defaultValue={defaultValue} />
      <FileUpload kind="PHOTO" multiple onUploaded={append} />
    </div>
  );
}
