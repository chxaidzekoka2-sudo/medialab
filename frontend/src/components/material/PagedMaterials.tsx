"use client";

import { useTranslations } from "next-intl";
import type { ReactNode } from "react";
import { useMaterials } from "@/api/materials/list";
import type { Material, MaterialPage, MaterialsParams } from "@/api/materials/types";
import { Button } from "@/components/ui/Button";
import { StateMessage } from "@/components/ui/StateMessage";

type Props = {
  params: MaterialsParams;
  firstPage: MaterialPage;
  emptyText: string;
  children: (materials: Material[], totalItems: number) => ReactNode;
};

export function PagedMaterials({ params, firstPage, emptyText, children }: Props) {
  const t = useTranslations();
  const { data, hasNextPage, fetchNextPage, isFetchingNextPage, isError } = useMaterials(params, firstPage);
  const items = [...new Map(data.pages.flatMap((p) => p.items).map((m) => [m.publicId, m])).values()];

  if (items.length === 0) return <StateMessage state="empty" text={emptyText} />;

  return (
    <>
      {children(items, data.pages[0].totalItems)}
      {isError && (
        <div className="mt-8">
          <StateMessage state="error" text={t("states.error")} />
        </div>
      )}
      {hasNextPage && (
        <div className="mt-12 flex justify-center">
          <Button onClick={() => fetchNextPage()} disabled={isFetchingNextPage}>
            {isFetchingNextPage ? t("states.loading") : t("home.showMore")}
          </Button>
        </div>
      )}
    </>
  );
}
