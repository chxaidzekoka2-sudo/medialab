"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useMyMaterials } from "@/api/materials/panel-list";
import type { AdminMaterialPage } from "@/api/materials/types";
import { Pager } from "@/components/admin/Pager";
import { formatDate } from "@/components/material/format";
import { StateMessage } from "@/components/ui/StateMessage";
import { Table } from "@/components/ui/Table";
import { Link } from "@/i18n/navigation";

// საკუთარი მასალები ყველა სტატუსით: მხოლოდ შესულს ჩანს (BRD 6, „სტუდენტის პროფილი“).
export function MyMaterialsTable({ firstPage }: { firstPage: AdminMaterialPage }) {
  const t = useTranslations();
  const [page, setPage] = useState(0);
  const { data, isError } = useMyMaterials(page, firstPage);

  if (isError) return <StateMessage state="error" text={t("states.error")} />;
  if (!data) return <StateMessage state="loading" text={t("states.loading")} />;
  if (data.items.length === 0) return <StateMessage state="empty" text={t("admin.my.empty")} />;

  return (
    <>
      <Table
        rows={data.items}
        rowKey={(row) => row.publicId}
        columns={[
          {
            key: "title",
            header: t("table.title"),
            cell: (row) => (
              <>
                <Link href={`/admin/my/${row.publicId}`} className="font-bold text-navy underline">
                  {row.title}
                </Link>
                <p className="text-meta text-muted">{row.sectionBrand}</p>
                <p className="text-meta text-muted sm:hidden">{t(`admin.status.${row.status}`)}</p>
              </>
            ),
          },
          {
            key: "status",
            header: t("admin.actions.status"),
            wideOnly: true,
            cell: (row) => (
              <>
                {t(`admin.status.${row.status}`)}
                {row.requestKind && <p className="text-meta text-muted">{t(`admin.review.kind.${row.requestKind}`)}</p>}
              </>
            ),
          },
          { key: "date", header: t("table.date"), wideOnly: true, cell: (row) => (row.publishedAt ? formatDate(row.publishedAt) : "—") },
        ]}
      />
      <Pager page={page} totalPages={data.totalPages} onPage={setPage} />
    </>
  );
}
