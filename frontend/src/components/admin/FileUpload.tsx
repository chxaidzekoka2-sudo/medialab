"use client";

import { useTranslations } from "next-intl";
import { useEffect } from "react";
import { fileKinds, type FileKind } from "@/api/files/types";
import { useUploadFile } from "@/api/files/upload";
import { FilePicker } from "./FilePicker";

type Props = { kind: FileKind; multiple?: boolean; onUploaded: (url: string) => void };

export function FileUpload({ kind, multiple, onUploaded }: Props) {
  const t = useTranslations("admin.upload");
  const { mutate, isPending, error, reset } = useUploadFile(kind, onUploaded);

  // გვერდის დატოვებისას ძველი შეცდომა იშლება.
  useEffect(() => reset, [reset]);

  return (
    <FilePicker
      accept={fileKinds[kind].accept}
      kind={kind}
      hint={t(`hint.${kind}`)}
      multiple={multiple}
      isPending={isPending}
      error={error}
      onFiles={mutate}
    />
  );
}
