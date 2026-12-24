"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import type { QueuePage } from "@/api/materials/types";
import { useReviewQueue } from "@/api/review/list";
import { StateMessage } from "@/components/ui/StateMessage";
import { QueueTable } from "./QueueTable";

export function ReviewQueue({ firstPage }: { firstPage: QueuePage }) {
  const t = useTranslations();
  const [page, setPage] = useState(0);
  const { data, isError } = useReviewQueue(page, firstPage);

  if (isError) return <StateMessage state="error" text={t("states.error")} />;
  if (!data) return <StateMessage state="loading" text={t("states.loading")} />;
  if (data.items.length === 0 && page > 0) setPage(page - 1);
  if (data.items.length === 0) return <StateMessage state="empty" text={t("admin.review.empty")} />;

  return (
    <QueueTable rows={data.items} href={(row) => `/admin/review/${row.publicId}`} page={page} totalPages={data.totalPages} onPage={setPage} />
  );
}
