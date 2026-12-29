"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useAdminNews } from "@/api/news/admin-list";
import type { AdminNewsPage } from "@/api/news/types";
import { ContentTable } from "@/components/admin/ContentTable";
import { StateMessage } from "@/components/ui/StateMessage";
import { NewsActions } from "./NewsActions";

export function NewsTable({ firstPage }: { firstPage: AdminNewsPage }) {
  const t = useTranslations();
  const [page, setPage] = useState(0);
  const { data, isError } = useAdminNews(page, firstPage);

  // ბოლო გვერდის ბოლო ჩანაწერი რომ წაიშალა, წინა გვერდზე ვბრუნდებით.
  if (data && page > 0 && page >= data.totalPages) setPage(Math.max(0, data.totalPages - 1));

  if (isError) return <StateMessage state="error" text={t("news.error")} />;
  if (!data) return <StateMessage state="loading" text={t("states.loading")} />;
  if (data.items.length === 0) return <StateMessage state="empty" text={t("news.empty")} />;

  return (
    <ContentTable
      rows={data.items}
      editPath="/admin/news"
      actions={(row) => <NewsActions publicId={row.publicId} title={row.title} status={row.status as AdminNewsPage["items"][number]["status"]} />}
      page={page}
      totalPages={data.totalPages}
      onPage={setPage}
    />
  );
}
