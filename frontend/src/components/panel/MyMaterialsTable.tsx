"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useMyMaterials } from "@/api/materials/my-list";
import type { AdminMaterialPage } from "@/api/materials/types";
import { ContentTable } from "@/components/admin/ContentTable";
import { StateMessage } from "@/components/ui/StateMessage";
import { ChangeLabel } from "./ChangeLabel";
import { canSubmit } from "./canEdit";
import { SubmitAction } from "./SubmitAction";

export function MyMaterialsTable({ firstPage }: { firstPage: AdminMaterialPage }) {
  const t = useTranslations();
  const [page, setPage] = useState(0);
  const { data, isError } = useMyMaterials(page, firstPage);

  if (isError) return <StateMessage state="error" text={t("states.error")} />;
  if (!data) return <StateMessage state="loading" text={t("states.loading")} />;
  if (data.items.length === 0) return <StateMessage state="empty" text={t("panel.empty")} />;

  return (
    <ContentTable
      rows={data.items.map((item) => ({ ...item, note: item.sectionBrand, state: <ChangeLabel change={item.change} /> }))}
      editPath="/panel"
      actions={(row) => canSubmit(row) && <SubmitAction publicId={row.publicId} title={row.title} />}
      page={page}
      totalPages={data.totalPages}
      onPage={setPage}
    />
  );
}
