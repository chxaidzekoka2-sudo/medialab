"use client";

import UploadFileIcon from '@mui/icons-material/UploadFile';
import { useTranslations } from "next-intl";
import { useEffect, useRef } from "react";
import { fileKinds, type FileKind } from "@/api/files/types";
import { useUploadFile } from "@/api/files/upload";
import { Button } from "@/components/ui/Button";
import { apiErrors } from "@/lib/api-client";

type Props = { kind: FileKind; multiple?: boolean; onUploaded: (url: string) => void };

const errorKeys: Record<string, "tooLarge" | "unsupported" | "tooSmall" | "damaged"> = {
  [apiErrors.tooLarge]: "tooLarge",
  [apiErrors.unsupported]: "unsupported",
  [apiErrors.tooSmall]: "tooSmall",
  [apiErrors.damaged]: "damaged",
};

export function FileUpload({ kind, multiple, onUploaded }: Props) {
  const t = useTranslations("admin.upload");
  const input = useRef<HTMLInputElement>(null);
  const { mutate, isPending, error, reset } = useUploadFile(kind, onUploaded);

  // გვერდის დატოვებისას ძველი შეცდომა იშლება.
  useEffect(() => reset, [reset]);

  return (
    <div className="flex flex-col items-start gap-1">
      <input
        ref={input}
        type="file"
        accept={fileKinds[kind].accept}
        multiple={multiple}
        hidden
        data-kind={kind}
        onChange={(event) => {
          const files = Array.from(event.target.files ?? []);
          event.target.value = ""; // იგივე ფაილი ხელახლაც აირჩევა
          if (files.length > 0) mutate(files);
        }}
      />
      <Button onClick={() => input.current?.click()} disabled={isPending}>
        <span className="inline-flex items-center gap-2">
          <UploadFileIcon fontSize="small" />
          {isPending ? t("uploading") : t(multiple ? "chooseMany" : "choose")}
        </span>
      </Button>
      <p className="text-meta text-muted">{t(`hint.${kind}`)}</p>
      {error && (
        <p role="alert" className="text-meta font-bold text-ink">
          {t(`errors.${errorKeys[error.message] ?? "failed"}`)}
        </p>
      )}
    </div>
  );
}
