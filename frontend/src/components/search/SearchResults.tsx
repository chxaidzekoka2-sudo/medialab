"use client";

import { useTranslations } from "next-intl";
import type { MaterialPage, MaterialsParams } from "@/api/materials/types";
import { MaterialGrid } from "@/components/material/MaterialGrid";
import { PagedMaterials } from "@/components/material/PagedMaterials";

type Props = { params: MaterialsParams; firstPage: MaterialPage };

// PUB-013.
export function SearchResults({ params, firstPage }: Props) {
  const t = useTranslations("search");

  return (
    <PagedMaterials params={params} firstPage={firstPage} emptyText={t("none")}>
      {(materials, totalItems) => (
        <>
          <p className="mb-8 text-body text-muted">{t("count", { count: totalItems })}</p>
          <MaterialGrid materials={materials} columns={4} />
        </>
      )}
    </PagedMaterials>
  );
}
