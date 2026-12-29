"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useAnalytics } from "@/api/analytics/list";
import type { AnalyticsPage } from "@/api/analytics/types";
import { Pager } from "@/components/admin/Pager";
import { StateMessage } from "@/components/ui/StateMessage";
import { Table } from "@/components/ui/Table";

export function AnalyticsTable({ firstPage }: { firstPage: AnalyticsPage }) {
  const t = useTranslations();
  const [page, setPage] = useState(0);
  const { data, isError } = useAnalytics(page, firstPage);

  if (isError) return <StateMessage state="error" text={t("admin.analytics.error")} />;
  if (!data) return <StateMessage state="loading" text={t("states.loading")} />;
  if (data.items.length === 0) return <StateMessage state="empty" text={t("admin.analytics.empty")} />;

  return (
    <>
      <Table
        rows={data.items}
        rowKey={(row) => String(row.id)}
        columns={[
          {
            key: "uploader",
            header: t("admin.analytics.uploader"),
            cell: (row) => (
              <>
                <p className="font-bold break-words">
                  {row.firstName} {row.lastName}
                </p>
                <p className="text-meta break-all text-muted">{row.email}</p>
                {/* ტელეფონზე რაოდენობები სახელის ქვეშაა. */}
                <p className="mt-2 text-meta sm:hidden">
                  {t("admin.analytics.approved")}: {row.approved} · {t("admin.analytics.rejected")}: {row.rejected}
                </p>
              </>
            ),
          },
          { key: "approved", header: t("admin.analytics.approved"), wideOnly: true, cell: (row) => row.approved },
          { key: "rejected", header: t("admin.analytics.rejected"), wideOnly: true, cell: (row) => row.rejected },
        ]}
      />
      <Pager page={page} totalPages={data.totalPages} onPage={setPage} />
    </>
  );
}
