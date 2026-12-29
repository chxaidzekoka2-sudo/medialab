"use client";

import UploadFileIcon from '@mui/icons-material/UploadFile';
import { useTranslations } from "next-intl";
import { useRef } from "react";
import { Button } from "@/components/ui/Button";
import { apiErrors } from "@/lib/api-client";

type Props = {
  accept: string;
  kind: string;
  hint: string;
  multiple?: boolean;
  isPending: boolean;
  error: Error | null;
  onFiles: (files: File[]) => void;
};

const errorKeys: Record<string, "tooLarge" | "unsupported" | "tooSmall" | "damaged" | "tooMany"> = {
  [apiErrors.tooLarge]: "tooLarge",
  [apiErrors.unsupported]: "unsupported",
  [apiErrors.tooSmall]: "tooSmall",
  [apiErrors.damaged]: "damaged",
  [apiErrors.tooMany]: "tooMany",
};

// ფაილის არჩევის ღილაკი, მინიშნება და შეცდომა. თვითონ არაფერს ტვირთავს.
export function FilePicker({ accept, kind, hint, multiple, isPending, error, onFiles }: Props) {
  const t = useTranslations("admin.upload");
  const input = useRef<HTMLInputElement>(null);

  return (
    <div className="flex flex-col items-start gap-1">
      <input
        ref={input}
        type="file"
        accept={accept}
        multiple={multiple}
        hidden
        data-kind={kind}
        onChange={(event) => {
          const files = Array.from(event.target.files ?? []);
          event.target.value = ""; // იგივე ფაილი ხელახლაც აირჩევა
          if (files.length > 0) onFiles(files);
        }}
      />
      <Button onClick={() => input.current?.click()} disabled={isPending}>
        <span className="inline-flex items-center gap-2">
          <UploadFileIcon fontSize="small" />
          {isPending ? t("uploading") : t(multiple ? "chooseMany" : "choose")}
        </span>
      </Button>
      <p className="text-meta text-muted">{hint}</p>
      {error && (
        <p role="alert" className="text-meta font-bold text-ink">
          {t(`errors.${errorKeys[error.message] ?? "failed"}`)}
        </p>
      )}
    </div>
  );
}
