"use client";

import { useTranslations } from "next-intl";
import { useMaterials } from "@/api/materials/list";
import type { MaterialPage, MaterialsParams } from "@/api/materials/types";
import { materialHref, materialMeta } from "@/components/material/format";
import { SectionIcon } from "@/components/material/SectionIcon";
import { useMaterialText } from "@/components/material/useMaterialText";
import { Button } from "@/components/ui/Button";
import { Card } from "@/components/ui/Card";
import { StateMessage } from "@/components/ui/StateMessage";

type Props = { params: MaterialsParams; firstPage: MaterialPage };

// PUB-013.
export function SearchResults({ params, firstPage }: Props) {
  const t = useTranslations();
  const text = useMaterialText();
  const { data, hasNextPage, fetchNextPage, isFetchingNextPage, isError } = useMaterials(params, firstPage);
  const items = [...new Map(data.pages.flatMap((p) => p.items).map((m) => [m.publicId, m])).values()];

  if (items.length === 0) return <StateMessage state="empty" text={t("search.none")} />;

  return (
    <>
      <p className="text-body text-muted">{t("search.count", { count: data.pages[0].totalItems })}</p>
      <ul className="mt-8 grid gap-x-8 gap-y-12 sm:grid-cols-2 lg:grid-cols-4">
        {items.map((m) => {
          const badge = text.badge(m);
          return (
            <li key={m.publicId}>
              <Card
                href={materialHref(m)}
                image={m.coverUrl}
                badge={badge ? { icon: <SectionIcon code={m.section.code} fontSize="inherit" />, text: badge } : undefined}
                eyebrow={text.eyebrow(m)}
                title={m.title}
                meta={materialMeta(m)}
              />
            </li>
          );
        })}
      </ul>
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
