"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useHistory } from "@/api/history/list";
import type { HistoryPage } from "@/api/history/types";
import { Pager } from "@/components/admin/Pager";
import { formatDateTime } from "@/components/material/format";
import { StateMessage } from "@/components/ui/StateMessage";
import { Table } from "@/components/ui/Table";

// ვინ რა გააკეთა და როდის (BRD 7, „მოქმედებების ისტორია“).
export function HistoryTable({ firstPage }: { firstPage: HistoryPage }) {
  const t = useTranslations("admin.history");
  const states = useTranslations("states");
  const [page, setPage] = useState(0);
  const { data, isError } = useHistory(page, firstPage);

  if (isError) return <StateMessage state="error" text={states("error")} />;
  if (!data) return <StateMessage state="loading" text={states("loading")} />;
  if (data.items.length === 0) return <StateMessage state="empty" text={t("empty")} />;

  return (
    <>
      <Table
        rows={data.items}
        rowKey={(row) => String(row.id)}
        columns={[
          { key: "when", header: t("when"), cell: (row) => <span className="whitespace-nowrap">{formatDateTime(row.at)}</span> },
          {
            key: "what",
            header: t("what"),
            cell: (row) => (
              <>
                <span className="font-bold">{row.actorName}</span> {t(`actions.${row.action}`)}
                <p className="text-meta text-muted">{row.materialTitle ?? row.targetName}</p>
                {row.comment && <p className="text-meta text-muted">„{row.comment}“</p>}
              </>
            ),
          },
        ]}
      />
      <Pager page={page} totalPages={data.totalPages} onPage={setPage} />
    </>
  );
}
