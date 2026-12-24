"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useMaterialRequests } from "@/api/material-requests/list";
import type { QueuePage } from "@/api/materials/types";
import { QueueTable } from "@/components/admin/review/QueueTable";
import { StateMessage } from "@/components/ui/StateMessage";
import { RemovalActions } from "./RemovalActions";

export function RemovalQueue({ firstPage }: { firstPage: QueuePage }) {
  const t = useTranslations();
  const [page, setPage] = useState(0);
  const { data, isError } = useMaterialRequests(page, firstPage);

  if (isError) return <StateMessage state="error" text={t("states.error")} />;
  if (!data) return <StateMessage state="loading" text={t("states.loading")} />;
  if (data.items.length === 0 && page > 0) setPage(page - 1);
  if (data.items.length === 0) return <StateMessage state="empty" text={t("admin.materialRequests.empty")} />;

  return (
    <QueueTable
      rows={data.items}
      href={(row) => `/admin/materials/${row.publicId}`}
      actions={(row) => <RemovalActions row={row} />}
      page={page}
      totalPages={data.totalPages}
      onPage={setPage}
    />
  );
}
