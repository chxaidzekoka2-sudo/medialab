"use client";

import { useTranslations } from "next-intl";
import { useMaterials } from "@/api/materials/list";
import type { MaterialPage, MaterialsParams } from "@/api/materials/types";
import { formatDate, formatDuration, materialHref, materialMeta } from "@/components/material/format";
import { Button } from "@/components/ui/Button";
import { StateMessage } from "@/components/ui/StateMessage";
import { Table } from "@/components/ui/Table";
import { Link } from "@/i18n/navigation";

type Props = { params: MaterialsParams; firstPage: MaterialPage };

// PUB-005.
export function AudioList({ params, firstPage }: Props) {
  const t = useTranslations();
  const { data, hasNextPage, fetchNextPage, isFetchingNextPage, isError } = useMaterials(params, firstPage);
  const rows = [...new Map(data.pages.flatMap((p) => p.items).map((m) => [m.publicId, m])).values()];

  if (rows.length === 0) {
    const filtered = Boolean(params.year || params.semester);
    return <StateMessage state="empty" text={t(filtered ? "states.noMatch" : "states.empty")} />;
  }

  return (
    <>
      <Table
        rows={rows}
        rowKey={(m) => m.publicId}
        columns={[
          {
            key: "title",
            header: t("table.title"),
            cell: (m) => (
              <>
                <Link href={materialHref(m)} className="font-bold text-ink hover:underline">
                  {m.title}
                </Link>
                <span className="block text-meta text-muted sm:hidden">{materialMeta(m)}</span>
              </>
            ),
          },
          { key: "author", wideOnly: true, header: t("table.author"), cell: (m) => m.authors.map((a) => `${a.firstName} ${a.lastName}`).join(", ") },
          { key: "date", wideOnly: true, header: t("table.date"), cell: (m) => formatDate(m.publishedAt) },
          { key: "duration", header: t("table.duration"), cell: (m) => (m.durationSeconds ? formatDuration(m.durationSeconds) : "") },
        ]}
      />
      {isError && (
        <div className="mt-8">
          <StateMessage state="error" text={t("states.error")} />
        </div>
      )}
      {hasNextPage && (
        <div className="mt-10 flex justify-center">
          <Button onClick={() => fetchNextPage()} disabled={isFetchingNextPage}>
            {isFetchingNextPage ? t("states.loading") : t("home.showMore")}
          </Button>
        </div>
      )}
    </>
  );
}
