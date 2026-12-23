"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useAdminNews } from "@/api/news/admin-list";
import type { AdminNewsPage } from "@/api/news/types";
import { formatDate } from "@/components/material/format";
import { Button } from "@/components/ui/Button";
import { StateMessage } from "@/components/ui/StateMessage";
import { Table } from "@/components/ui/Table";
import { Link } from "@/i18n/navigation";
import { NewsActions } from "./NewsActions";

export function NewsTable({ firstPage }: { firstPage: AdminNewsPage }) {
  const t = useTranslations();
  const [page, setPage] = useState(0);
  const { data, isError } = useAdminNews(page, firstPage);

  if (isError) return <StateMessage state="error" text={t("news.error")} />;
  if (!data) return <StateMessage state="loading" text={t("states.loading")} />;
  if (data.items.length === 0) return <StateMessage state="empty" text={t("news.empty")} />;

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
                <Link href={`/admin/news/${row.publicId}`} className="font-bold text-navy underline">
                  {row.title}
                </Link>
                {/* ტელეფონზე სტატუსი და ღილაკი სათაურის ქვეშაა, რომ ეკრანზე დაეტიოს. */}
                <div className="mt-2 flex flex-col items-start gap-2 sm:hidden">
                  <p className="text-meta text-muted">{t(`admin.news.${row.status}`)}</p>
                  <NewsActions {...row} />
                </div>
              </>
            ),
          },
          { key: "status", header: t("admin.news.status"), wideOnly: true, cell: (row) => t(`admin.news.${row.status}`) },
          {
            key: "date",
            header: t("table.date"),
            wideOnly: true,
            cell: (row) => (row.publishedAt ? formatDate(row.publishedAt) : "—"),
          },
          { key: "actions", header: "", wideOnly: true, cell: (row) => <NewsActions {...row} /> },
        ]}
      />
      {data.totalPages > 1 && (
        <div className="flex items-center justify-center gap-4">
          <Button onClick={() => setPage(page - 1)} disabled={page === 0}>
            {t("admin.news.previous")}
          </Button>
          <p className="text-meta text-muted">{page + 1} / {data.totalPages}</p>
          <Button onClick={() => setPage(page + 1)} disabled={page + 1 >= data.totalPages}>
            {t("admin.news.next")}
          </Button>
        </div>
      )}
    </>
  );
}
