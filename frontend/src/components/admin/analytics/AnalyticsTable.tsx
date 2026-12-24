"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useAnalytics } from "@/api/analytics/list";
import type { AnalyticsPage } from "@/api/analytics/types";
import { Pager } from "@/components/admin/Pager";
import { StateMessage } from "@/components/ui/StateMessage";
import { Table } from "@/components/ui/Table";

// თითო სტუდენტის დადასტურებული და უარყოფილი მასალები (BRD 10). დამხმარე მონაცემია, შეფასება არ არის.
export function AnalyticsTable({ firstPage }: { firstPage: AnalyticsPage }) {
  const t = useTranslations("admin.analytics");
  const states = useTranslations("states");
  const [page, setPage] = useState(0);
  const { data, isError } = useAnalytics(page, firstPage);

  if (isError) return <StateMessage state="error" text={states("error")} />;
  if (!data) return <StateMessage state="loading" text={states("loading")} />;
  if (data.items.length === 0) return <StateMessage state="empty" text={t("empty")} />;

  const number = "text-right tabular-nums";
  return (
    <>
      <Table
        rows={data.items}
        rowKey={(row) => String(row.userId)}
        columns={[
          {
            key: "who",
            header: t("who"),
            cell: (row) => (
              <>
                <span className="font-bold">
                  {row.firstName} {row.lastName}
                </span>
                <p className="text-meta text-muted">{row.email}</p>
              </>
            ),
          },
          { key: "approved", header: t("approved"), cell: (row) => <p className={number}>{row.approved}</p> },
          { key: "rejected", header: t("rejected"), cell: (row) => <p className={number}>{row.rejected}</p> },
          { key: "total", header: t("total"), cell: (row) => <p className={number}>{row.total}</p> },
        ]}
      />
      <Pager page={page} totalPages={data.totalPages} onPage={setPage} />
    </>
  );
}
