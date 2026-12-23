import { useTranslations } from "next-intl";
import type { ReactNode } from "react";
import type { MaterialStatus } from "@/api/materials/types";
import { formatDate } from "@/components/material/format";
import { Button } from "@/components/ui/Button";
import { Table } from "@/components/ui/Table";
import { Link } from "@/i18n/navigation";

type Row = { publicId: string; title: string; status: MaterialStatus; publishedAt: string | null; note?: string };

type Props = {
  rows: Row[];
  editPath: string;
  actions: (row: Row) => ReactNode;
  page: number;
  totalPages: number;
  onPage: (page: number) => void;
};

export function ContentTable({ rows, editPath, actions, page, totalPages, onPage }: Props) {
  const t = useTranslations();

  return (
    <>
      <Table
        rows={rows}
        rowKey={(row) => row.publicId}
        columns={[
          {
            key: "title",
            header: t("table.title"),
            cell: (row) => (
              <>
                <Link href={`${editPath}/${row.publicId}`} className="font-bold text-navy underline">
                  {row.title}
                </Link>
                {row.note && <p className="text-meta text-muted">{row.note}</p>}
                {/* ტელეფონზე სტატუსი და ღილაკი სათაურის ქვეშაა, რომ ეკრანზე დაეტიოს. */}
                <div className="mt-2 flex flex-col items-start gap-2 sm:hidden">
                  <p className="text-meta text-muted">{t(`admin.status.${row.status}`)}</p>
                  {actions(row)}
                </div>
              </>
            ),
          },
          { key: "status", header: t("admin.actions.status"), wideOnly: true, cell: (row) => t(`admin.status.${row.status}`) },
          {
            key: "date",
            header: t("table.date"),
            wideOnly: true,
            cell: (row) => (row.publishedAt ? formatDate(row.publishedAt) : "—"),
          },
          { key: "actions", header: "", wideOnly: true, cell: actions },
        ]}
      />
      {totalPages > 1 && (
        <div className="flex items-center justify-center gap-4">
          <Button onClick={() => onPage(page - 1)} disabled={page === 0}>
            {t("admin.actions.previous")}
          </Button>
          <p className="text-meta text-muted">{page + 1} / {totalPages}</p>
          <Button onClick={() => onPage(page + 1)} disabled={page + 1 >= totalPages}>
            {t("admin.actions.next")}
          </Button>
        </div>
      )}
    </>
  );
}
