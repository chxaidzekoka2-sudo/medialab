"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useAudit } from "@/api/audit/list";
import type { AuditPage } from "@/api/audit/types";
import { Pager } from "@/components/admin/Pager";
import { formatDateTime } from "@/components/material/format";
import { StateMessage } from "@/components/ui/StateMessage";
import { Table } from "@/components/ui/Table";

type Row = AuditPage["items"][number];

export function HistoryTable({ firstPage }: { firstPage: AuditPage }) {
  const t = useTranslations();
  const [page, setPage] = useState(0);
  const { data, isError } = useAudit(page, firstPage);

  if (isError) return <StateMessage state="error" text={t("admin.history.error")} />;
  if (!data) return <StateMessage state="loading" text={t("states.loading")} />;
  if (data.items.length === 0) return <StateMessage state="empty" text={t("admin.history.empty")} />;

  const action = (row: Row) => t(`admin.history.actions.${row.action}`);
  const role = (row: Row) => (row.role ? t(`auth.roles.${row.role}`) : "—");
  const actor = (row: Row) => row.actorName ?? t("admin.history.system");

  return (
    <>
      <Table
        rows={data.items}
        rowKey={(row) => String(row.id)}
        columns={[
          {
            key: "user",
            header: t("admin.history.user"),
            cell: (row) => (
              <>
                <p className="font-bold break-words">{row.userName ?? row.materialTitle}</p>
                <p className="text-meta break-all text-muted">{row.userEmail ?? t(row.action === "NEWS_DELETED" ? "admin.history.news" : "admin.history.material")}</p>
                {/* ტელეფონზე დანარჩენი სახელის ქვეშაა. */}
                <div className="mt-2 text-meta sm:hidden">
                  <p>
                    {row.role ? `${action(row)} · ${role(row)}` : action(row)}
                  </p>
                  <p className="text-muted">
                    {actor(row)} · {formatDateTime(row.createdAt)}
                  </p>
                </div>
              </>
            ),
          },
          { key: "action", header: t("admin.history.action"), wideOnly: true, cell: action },
          { key: "role", header: t("auth.role"), wideOnly: true, cell: role },
          { key: "actor", header: t("admin.history.actor"), wideOnly: true, cell: actor },
          { key: "date", header: t("table.date"), wideOnly: true, cell: (row) => formatDateTime(row.createdAt) },
        ]}
      />
      <Pager page={page} totalPages={data.totalPages} onPage={setPage} />
    </>
  );
}
