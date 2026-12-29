"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import type { VersionPage } from "@/api/materials/types";
import { useVersions } from "@/api/materials/versions";
import { Pager } from "@/components/admin/Pager";
import { formatDateTime } from "@/components/material/format";
import { StateMessage } from "@/components/ui/StateMessage";
import { Table } from "@/components/ui/Table";
import { Link } from "@/i18n/navigation";

export function VersionsTable({ publicId, firstPage }: { publicId: string; firstPage: VersionPage }) {
  const t = useTranslations();
  const [page, setPage] = useState(0);
  const { data, isError, isPending } = useVersions(publicId, page, firstPage);

  if (isPending) return <StateMessage state="loading" text={t("states.loading")} />;
  if (isError || !data) return <StateMessage state="error" text={t("admin.versions.error")} />;
  if (data.items.length === 0) return <StateMessage state="empty" text={t("admin.versions.empty")} />;

  return (
    <>
      <Table
        rows={data.items}
        rowKey={(row) => String(row.number)}
        columns={[
          {
            key: "title",
            header: t("admin.versions.material"),
            cell: (row) => (
              <>
                <Link href={`/admin/materials/${publicId}/versions/${row.number}`} className="font-bold break-words text-navy underline">
                  {row.title}
                </Link>
                <p className="text-meta text-muted">{t("admin.versions.one", { number: row.number })}</p>
                {/* ტელეფონზე დანარჩენი სათაურის ქვეშაა. */}
                <p className="mt-2 text-meta text-muted sm:hidden">
                  {row.replacedByName} · {formatDateTime(row.replacedAt)}
                </p>
              </>
            ),
          },
          { key: "date", header: t("admin.versions.replacedAt"), wideOnly: true, cell: (row) => formatDateTime(row.replacedAt) },
          { key: "by", header: t("admin.versions.replacedBy"), wideOnly: true, cell: (row) => row.replacedByName },
        ]}
      />
      <Pager page={page} totalPages={data.totalPages} onPage={setPage} />
    </>
  );
}
