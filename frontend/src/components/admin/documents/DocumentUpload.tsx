"use client";

import { useTranslations } from "next-intl";
import { useEffect } from "react";
import type { DocumentKind } from "@/api/documents/types";
import { useUploadDocument } from "@/api/documents/upload";
import { FilePicker } from "@/components/admin/FilePicker";
import { useRouter } from "@/i18n/navigation";

export function DocumentUpload({ kind }: { kind: DocumentKind }) {
  const t = useTranslations("admin.documents");
  const router = useRouter();
  const { mutate, isPending, isSuccess, error, reset } = useUploadDocument(kind);

  useEffect(() => reset, [reset]);

  return (
    <div className="flex flex-col gap-2">
      <FilePicker
        accept="application/pdf"
        kind={kind}
        hint={t("fileHint")}
        isPending={isPending}
        error={error}
        // refresh: საიტის ბოლოში ბმული სერვერზე იქმნება და ისიც უნდა განახლდეს.
        onFiles={([file]) => mutate(file, { onSuccess: () => router.refresh() })}
      />
      {isSuccess && (
        <p role="status" className="text-meta font-bold text-ink">
          {t("saved")}
        </p>
      )}
    </div>
  );
}
