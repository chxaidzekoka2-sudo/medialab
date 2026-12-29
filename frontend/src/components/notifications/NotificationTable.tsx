"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useNotifications } from "@/api/notifications/list";
import { useReadNotification } from "@/api/notifications/read";
import { useReadAllNotifications } from "@/api/notifications/read-all";
import type { Notification, NotificationPage } from "@/api/notifications/types";
import { Pager } from "@/components/admin/Pager";
import { FormAlert } from "@/components/auth/FormAlert";
import { formatDateTime } from "@/components/material/format";
import { Button } from "@/components/ui/Button";
import { StateMessage } from "@/components/ui/StateMessage";
import { Table } from "@/components/ui/Table";
import { Link } from "@/i18n/navigation";
import { notificationHref } from "./notificationHref";

export function NotificationTable({ firstPage }: { firstPage: NotificationPage }) {
  const t = useTranslations();
  const [page, setPage] = useState(0);
  const { data, isError } = useNotifications(page, firstPage);
  const read = useReadNotification();
  const readAll = useReadAllNotifications();

  if (isError) return <StateMessage state="error" text={t("states.error")} />;
  if (!data) return <StateMessage state="loading" text={t("states.loading")} />;
  if (data.items.length === 0) return <StateMessage state="empty" text={t("notifications.empty")} />;

  const text = (row: Notification) =>
    t(`notifications.kinds.${row.kind}`, { title: row.materialTitle ?? "", name: row.personName ?? "" });

  return (
    <>
      <div className="flex flex-col items-start gap-1">
        <Button onClick={() => readAll.mutate()} disabled={readAll.isPending}>
          {t("notifications.readAll")}
        </Button>
        <FormAlert message={readAll.isError ? t("admin.failed") : null} />
      </div>
      <Table
        rows={data.items}
        rowKey={(row) => String(row.id)}
        columns={[
          {
            key: "text",
            header: t("notifications.text"),
            cell: (row) => (
              <>
                {!row.read && <p className="text-eyebrow font-bold text-indigo">{t("notifications.new")}</p>}
                <Link
                  href={notificationHref(row)}
                  onClick={() => !row.read && read.mutate(row.id)}
                  className={`break-words text-navy underline ${row.read ? "" : "font-bold"}`}
                >
                  {text(row)}
                </Link>
                <p className="mt-1 text-meta text-muted sm:hidden">{formatDateTime(row.createdAt)}</p>
              </>
            ),
          },
          { key: "date", header: t("table.date"), wideOnly: true, cell: (row) => formatDateTime(row.createdAt) },
        ]}
      />
      <Pager page={page} totalPages={data.totalPages} onPage={setPage} />
    </>
  );
}
