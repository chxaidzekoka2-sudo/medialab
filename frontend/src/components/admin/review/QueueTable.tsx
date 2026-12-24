import { useTranslations } from "next-intl";
import type { ReactNode } from "react";
import type { QueueRow } from "@/api/materials/types";
import { Pager } from "@/components/admin/Pager";
import { formatDate } from "@/components/material/format";
import { Table } from "@/components/ui/Table";
import { Link } from "@/i18n/navigation";

type Props = {
  rows: QueueRow[];
  href: (row: QueueRow) => string;
  actions?: (row: QueueRow) => ReactNode;
  page: number;
  totalPages: number;
  onPage: (page: number) => void;
};

// დასადასტურებელი მოთხოვნები: რედაქტორისა და ადმინის რიგები. ძველი პირველია.
export function QueueTable({ rows, href, actions, page, totalPages, onPage }: Props) {
  const t = useTranslations("admin.review");

  return (
    <>
      <Table
        rows={rows}
        rowKey={(row) => row.publicId}
        columns={[
          {
            key: "title",
            header: t("preview"),
            cell: (row) => (
              <>
                <Link href={href(row)} className="font-bold text-navy underline">
                  {row.title}
                </Link>
                <p className="text-meta text-muted">
                  {t(`kind.${row.kind}`)} · {row.sectionBrand}
                </p>
                {actions && <div className="mt-2 sm:hidden">{actions(row)}</div>}
              </>
            ),
          },
          { key: "owner", header: t("owner"), wideOnly: true, cell: (row) => row.ownerName ?? "—" },
          { key: "since", header: t("since"), wideOnly: true, cell: (row) => (row.since ? formatDate(row.since) : "—") },
          ...(actions ? [{ key: "actions", header: "", wideOnly: true, cell: actions }] : []),
        ]}
      />
      <Pager page={page} totalPages={totalPages} onPage={onPage} />
    </>
  );
}
