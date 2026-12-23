"use client";

import type { MaterialPage, MaterialsParams } from "@/api/materials/types";
import { MaterialGrid } from "@/components/material/MaterialGrid";
import { PagedMaterials } from "@/components/material/PagedMaterials";

type Props = { params: MaterialsParams; firstPage: MaterialPage; emptyText: string };

export function CardList({ params, firstPage, emptyText }: Props) {
  return (
    <PagedMaterials params={params} firstPage={firstPage} emptyText={emptyText}>
      {(materials) => <MaterialGrid materials={materials} />}
    </PagedMaterials>
  );
}
