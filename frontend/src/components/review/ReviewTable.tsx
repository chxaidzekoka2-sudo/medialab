"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useReviews } from "@/api/review/list";
import type { ReviewPage } from "@/api/review/types";
import { Pager } from "@/components/admin/Pager";
import { formatDateTime } from "@/components/material/format";
import { StateMessage } from "@/components/ui/StateMessage";
import { Table } from "@/components/ui/Table";
import { Link } from "@/i18n/navigation";

export function ReviewTable({ firstPage }: { firstPage: ReviewPage }) {
  const t = useTranslations();
  const [page, setPage] = useState(0);
  const { data, isError } = useReviews(page, firstPage);

  if (isError) return <StateMessage state="error" text={t("states.error")} />;
  if (!data) return <StateMessage state="loading" text={t("states.loading")} />;
  // ბოლო გვერდი დაცარიელდა: წინაზე ვბრუნდებით.
  if (data.items.length === 0 && page > 0) setPage(page - 1);
  if (data.items.length === 0) return <StateMessage state="empty" text={t("review.empty")} />;

  return (
    <>
      <Table
        rows={data.items}
        rowKey={(row) => row.publicId}
        columns={[
          {
            key: "title",
            header: t("table.title"),
            cell: (row) => (
              <>
                <Link href={`/panel/review/${row.publicId}`} className="font-bold text-navy underline">
                  {row.title}
                </Link>
                <p className="text-meta text-muted">
                  {row.sectionBrand} · {t(`review.kinds.${row.kind}`)}
                </p>
                {/* ტელეფონზე დანარჩენი სათაურის ქვეშაა. */}
                <p className="mt-2 text-meta text-muted sm:hidden">
                  {[row.creatorName, formatDateTime(row.submittedAt)].filter(Boolean).join(" · ")}
                </p>
              </>
            ),
          },
          { key: "creator", header: t("review.creator"), wideOnly: true, cell: (row) => row.creatorName ?? "—" },
          { key: "date", header: t("review.submittedAt"), wideOnly: true, cell: (row) => formatDateTime(row.submittedAt) },
        ]}
      />
      <Pager page={page} totalPages={data.totalPages} onPage={setPage} />
    </>
  );
}
