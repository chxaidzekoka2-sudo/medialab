"use client";

import { useTranslations } from "next-intl";
import { useDocuments } from "@/api/documents/list";
import { documentKinds, type SiteDocument } from "@/api/documents/types";
import { formatDateTime } from "@/components/material/format";
import { DocumentUpload } from "./DocumentUpload";

export function DocumentList({ initial }: { initial: SiteDocument[] }) {
  const t = useTranslations();
  const { data } = useDocuments(initial);

  return (
    <ul className="grid gap-4 lg:grid-cols-2">
      {documentKinds.map((kind) => {
        const document = data.find((item) => item.kind === kind);
        return (
          <li key={kind} className="flex flex-col items-start gap-4 border-t border-line py-6">
            <h2 className="font-heading text-card text-navy">{t(`documents.kinds.${kind}`)}</h2>
            {document ? (
              <div className="text-meta">
                <p className="text-muted">{t("admin.documents.uploadedAt", { date: formatDateTime(document.uploadedAt) })}</p>
                <a href={document.url} target="_blank" rel="noopener" className="font-bold text-navy underline">
                  {t("admin.documents.open")}
                </a>
              </div>
            ) : (
              <p className="text-meta text-muted">{t("admin.documents.missing")}</p>
            )}
            <DocumentUpload kind={kind} />
          </li>
        );
      })}
    </ul>
  );
}
