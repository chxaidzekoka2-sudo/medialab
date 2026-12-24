"use client";

import { useTranslations } from "next-intl";
import { useRemoveDocument } from "@/api/documents/remove";
import { useReplaceDocument } from "@/api/documents/replace";
import type { DocumentCode, SiteDocument } from "@/api/documents/types";
import { ActionError } from "@/components/admin/ActionError";
import { ConfirmAction } from "@/components/admin/ConfirmAction";
import { FileUpload } from "@/components/admin/FileUpload";
import { formatDateTime } from "@/components/material/format";

type Props = { code: DocumentCode; document?: SiteDocument };

// ერთი დოკუმენტი: ატვირთვა მაშინვე ცვლის საჯარო ფაილს.
export function DocumentRow({ code, document }: Props) {
  const t = useTranslations("admin.documents");
  const names = useTranslations("documents");
  const replace = useReplaceDocument(code);
  const remove = useRemoveDocument(code);

  return (
    <li className="flex flex-col gap-4 rounded-base bg-surface px-6 py-6">
      <div>
        <h2 className="font-heading text-card text-navy">{names(code)}</h2>
        {document ? (
          <p className="text-meta text-muted">
            {t("updated", { when: formatDateTime(document.updatedAt) })} ·{" "}
            <a href={document.url} target="_blank" rel="noopener" className="text-navy underline">
              {t("open")}
            </a>
          </p>
        ) : (
          <p className="text-meta text-muted">{t("missing")}</p>
        )}
      </div>
      <div className="flex flex-wrap items-start gap-4">
        <FileUpload kind="DOCUMENT" onUploaded={(url) => replace.mutate(url)} />
        {document && (
          <ConfirmAction
            label={t("remove")}
            text={t("removeConfirm")}
            busy={remove.isPending}
            onConfirm={(close) => remove.mutate(undefined, { onSuccess: close })}
          />
        )}
      </div>
      {replace.isSuccess && !replace.isPending && <p role="status" className="text-meta text-ink">{t("saved")}</p>}
      <ActionError error={replace.error ?? remove.error} />
    </li>
  );
}
