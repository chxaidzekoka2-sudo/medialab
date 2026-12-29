"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useAdminMaterials } from "@/api/materials/admin-list";
import type { AdminMaterialPage } from "@/api/materials/types";
import { ContentTable } from "@/components/admin/ContentTable";
import { ChangeLabel } from "@/components/panel/ChangeLabel";
import { StateMessage } from "@/components/ui/StateMessage";
import { MaterialActions } from "./MaterialActions";

export function MaterialsTable({ firstPage }: { firstPage: AdminMaterialPage }) {
  const t = useTranslations("states");
  const [page, setPage] = useState(0);
  const { data, isError } = useAdminMaterials(page, firstPage);

  // ბოლო გვერდის ბოლო ჩანაწერი რომ წაიშალა, წინა გვერდზე ვბრუნდებით.
  if (data && page > 0 && page >= data.totalPages) setPage(Math.max(0, data.totalPages - 1));

  if (isError) return <StateMessage state="error" text={t("error")} />;
  if (!data) return <StateMessage state="loading" text={t("loading")} />;
  if (data.items.length === 0) return <StateMessage state="empty" text={t("empty")} />;

  return (
    <ContentTable
      rows={data.items.map((item) => ({ ...item, note: item.sectionBrand, state: <ChangeLabel change={item.change} /> }))}
      editPath="/admin/materials"
      actions={(row) => <MaterialActions publicId={row.publicId} title={row.title} status={row.status} />}
      page={page}
      totalPages={data.totalPages}
      onPage={setPage}
    />
  );
}
