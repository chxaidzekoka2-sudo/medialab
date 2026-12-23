"use client";

import { useTranslations } from "next-intl";
import type { MaterialPage, MaterialsParams } from "@/api/materials/types";
import { formatDate, formatDuration, materialHref, materialMeta } from "@/components/material/format";
import { PagedMaterials } from "@/components/material/PagedMaterials";
import { Table } from "@/components/ui/Table";
import { Link } from "@/i18n/navigation";

type Props = { params: MaterialsParams; firstPage: MaterialPage; emptyText: string };

// PUB-005.
export function AudioList({ params, firstPage, emptyText }: Props) {
  const t = useTranslations();

  return (
    <PagedMaterials params={params} firstPage={firstPage} emptyText={emptyText}>
      {(rows) => (
        <Table
          rows={rows}
          rowKey={(m) => m.publicId}
          columns={[
            {
              key: "title",
              header: t("table.title"),
              cell: (m) => (
                <>
                  <Link href={materialHref(m)} className="font-bold text-ink hover:underline">
                    {m.title}
                  </Link>
                  <span className="block text-meta text-muted sm:hidden">{materialMeta(m)}</span>
                </>
              ),
            },
            { key: "author", wideOnly: true, header: t("table.author"), cell: (m) => m.authors.map((a) => `${a.firstName} ${a.lastName}`).join(", ") },
            { key: "date", wideOnly: true, header: t("table.date"), cell: (m) => formatDate(m.publishedAt) },
            { key: "duration", header: t("table.duration"), cell: (m) => (m.durationSeconds ? formatDuration(m.durationSeconds) : "") },
          ]}
        />
      )}
    </PagedMaterials>
  );
}
