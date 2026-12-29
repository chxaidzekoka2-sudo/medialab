"use client";

import { useTranslations } from "next-intl";
import type { MaterialPage, MaterialsParams } from "@/api/materials/types";
import { MaterialGrid } from "@/components/material/MaterialGrid";
import { PagedMaterials } from "@/components/material/PagedMaterials";

type Props = { params: MaterialsParams; firstPage: MaterialPage };

export function ProfileWorks({ params, firstPage }: Props) {
  const t = useTranslations("profile");

  return (
    <PagedMaterials params={params} firstPage={firstPage} emptyText={t("empty")}>
      {(materials, totalItems) => (
        <>
          <p className="mb-8 text-body text-muted">{t("count", { count: totalItems })}</p>
          <MaterialGrid materials={materials} />
        </>
      )}
    </PagedMaterials>
  );
}
